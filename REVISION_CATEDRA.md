# Revisión tipo cátedra — Capit@l Humano (TP 2026)

> Revisión hecha el 25/11/2026 sobre la rama `docs/correcciones-entrega-final`, contra el enunciado v2026.4.1 y el TP8.
> Criterio: el de un docente exigente que aplica al pie de la letra la **regla 10** del enunciado:
> *"El desarrollo del sistema deberá adecuarse al diseño. Caso contrario el TP no estará aprobado."*
> Alcance: el de la **etapa 8 del enunciado**, que pide implementar **sólo los CU con diagrama de secuencia de las etapas 5 y 6**:
> CU020, CU021, CU023, CU025, CU026 y CU028. Además se agregaron el CU022 (modificar pregunta) y el CU033 (simulado).
> Lo que esta revisión pide para otros CU (sección 6 y lo que depende del CU001) queda **fuera de alcance**.

**Estado al 26/11/2026:** resueltos la sección 1 (salvo el usuario real de la auditoría, que depende del CU001),
los puntos de la sección 2 marcados con ✅, el código muerto (4.6) y los tests de `ResultadoCompetencia` (5.1).
`mvnw test`: **110 tests, 0 fallos**.

**Prioridades**

- 🔴 **Bloqueante:** un docente lo marca como desaprobado o pide reentrega.
- 🟠 **Grave:** el sistema hace algo distinto a lo especificado, o pierde o corrompe datos.
- 🟡 **Mejora:** calidad, prolijidad, consistencia.
- 🟢 **Suma nota:** no se exige, pero distingue al grupo.

---

## 0. Lo que verifiqué antes de opinar

| Chequeo | Resultado |
|---|---|
| `mvnw test` | ✅ 85 tests, 0 fallos |
| `tsc --noEmit` (frontend) | ✅ sin errores |
| Cobertura (JaCoCo) | `GestorPregunta` 144/147, `GestorEvaluacion` 355/360, `GestorOrdenMerito` 188/191 líneas. **`ResultadoCompetencia` 0/48**, y en 0 % también los DAO, los controladores, `GestorCompetencia`, `GestorPuesto` y `GestorCandidato` |
| `@Transactional` en todo el backend | ❌ **0 usos** |
| Bean Validation (`@Valid`, `@NotBlank`, `@Size`) | ❌ **0 usos** (la dependencia está en el `pom.xml` y no se usa) |
| `getInstancia()` de los gestores | Definido en los 6 gestores y **no se llama en ningún lado** |

---

## 1. 🔴 Defectos en lo ya implementado (corregir antes que nada)

> **Estado al 25/11/2026:** corregidos 1.1 a 1.6. El 1.7 está resuelto en parte: ya existe la tabla `auditoria` y la baja de preguntas
> deja su registro en la misma transacción, pero hasta implementar el CU001 el usuario que se guarda es fijo (`CONSULTOR`).
> Cómo se resolvió cada uno:
> - **1.1:** el servidor sólo acepta el bloque pendiente, nunca reescribe respuestas y no finaliza con preguntas sin responder. El 6.A ahora dice qué preguntas faltan (por letra).
> - **1.2:** al autenticarse, el candidato recibe un token de sesión (en la base se guarda sólo su hash SHA-256). Sin ese token, los endpoints del cuestionario responden 401.
> - **1.3:** al armar el cuestionario se guarda una copia del texto, las opciones y las ponderaciones (`cuestionario_pregunta` y `cuestionario_pregunta_item`), y el cuestionario se reconstruye desde esa copia.
> - **1.4:** `@Transactional` en todos los métodos de los gestores que escriben (en el CU026 con `noRollbackFor` para que el vencimiento quede registrado aunque se informe un error).
> - **1.5:** la clave lleva siempre al menos una letra y un dígito.
> - **1.6:** nueva columna `cuestionario.fecha_cambio_estado`; `ultimo_ingreso` sólo cambia cuando el candidato ingresa.
> - **Para levantar el sistema:** el esquema cambió, así que hay que recargar la base con `scripts\iniciar-entorno.ps1 -ResetDb`.

### 1.1 ✅ CU026: se puede saltear o reescribir bloques del cuestionario
`GestorEvaluacion.responderBloque` ([GestorEvaluacion.java:507](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorEvaluacion.java:507)) acepta **cualquier** número de bloque que mande el cliente:
- Si se manda `bloque = totalBloques` sin haber respondido los anteriores, el cuestionario **se finaliza como "Completo" con preguntas sin responder**, y el puntaje se calcula con respuestas faltantes.
- Si se manda un bloque ya respondido, `Cuestionario.agregarRespuesta` ([Cuestionario.java:287](api/src/main/java/ar/edu/utn/frsf/capitalhumano/model/Cuestionario.java:287)) **reemplaza** la respuesta anterior. El enunciado dice explícitamente: *"Una vez que un candidato completa un bloque no puede regresar a modificar alguna pregunta del mismo"*.
- **Corrección:** validar en el servidor que `bloque == calcularBloquePendiente(cuest)`, y rechazar respuestas a preguntas que ya tienen respuesta. Al finalizar, usar `hayPreguntasSinResponder` (hoy es código muerto, ver 4.6) como control final.

### 1.2 ✅ CU026: cualquiera puede responder el cuestionario de otro (IDOR)
Los endpoints `/{idEvaluacion}/cuestionario`, `/aceptar-instrucciones` y `/responder-bloque` ([EvaluacionController.java](api/src/main/java/ar/edu/utn/frsf/capitalhumano/controller/EvaluacionController.java)) **sólo piden el id de la evaluación**. La autenticación con documento y clave se hace una vez y después no se vuelve a exigir nada: con un id secuencial (1, 2, 3…) se puede abrir y contestar el cuestionario de cualquier candidato.
- **Corrección:** al autenticar, emitir un token de sesión del candidato (JWT o un token opaco guardado en la tabla) y exigirlo en cada llamada, verificando que corresponda a esa evaluación.

### 1.3 ✅ Borrar una pregunta rompe los cuestionarios en curso y pierde respuestas
- `CuestionarioDAOImpl.cargarPreguntasYRespuestas` ([CuestionarioDAOImpl.java:194](api/src/main/java/ar/edu/utn/frsf/capitalhumano/dao/impl/CuestionarioDAOImpl.java:194)) recarga cada pregunta con `preguntaDAO.buscarPorId`, que **filtra `eliminado = FALSE`**. Si se da de baja (CU023) una pregunta que ya estaba en un cuestionario, esa pregunta **desaparece del cuestionario**.
- Encima, `sincronizarPreguntasYRespuestas` ([CuestionarioDAOImpl.java:224](api/src/main/java/ar/edu/utn/frsf/capitalhumano/dao/impl/CuestionarioDAOImpl.java:224)) hace `DELETE` + reinserción de **todas** las preguntas y respuestas en cada bloque. Al guardar el siguiente bloque, la respuesta a esa pregunta **se borra físicamente de la base**.
- Lo mismo pasa con `PreguntaDAOImpl.actualizar` (pensado para CU022): borra y regenera las ponderaciones, y **cambia retroactivamente el puntaje** de cuestionarios ya respondidos si se recalculan.
- Esto viola el requerimiento especial del CU025: *"se debe garantizar que los cuestionarios generados para los candidatos se basen en el mismo modelo (competencias, factores, preguntas, opciones de respuestas)"*.
- **Corrección:** al armar el cuestionario, guardar una **copia (snapshot)** del texto de la pregunta, las opciones y sus ponderaciones en `cuestionario_pregunta` y `respuesta_completada`, y que el cálculo use esa copia y no las tablas vivas. Como mínimo, el DAO del cuestionario tiene que leer las preguntas **sin** filtrar `eliminado`.

### 1.4 ✅ Ninguna operación es transaccional
No hay ni un `@Transactional`. Operaciones que tocan varias tablas pueden quedar a medias si algo falla:
- `altaPregunta`: inserta `pregunta` y después cada `pregunta_item_ponderacion`. Si falla la segunda inserción, queda una pregunta sin ponderaciones.
- `iniciarEvaluacion` (CU025): recorre candidatos y por cada uno actualiza al candidato, inserta la evaluación e inserta el cuestionario. Si falla en el tercero, los dos primeros quedan evaluados y el usuario ve un error.
- `sincronizarPreguntasYRespuestas`: `DELETE` y después `INSERT`. Si se corta en el medio, **se pierden todas las respuestas** del candidato.
- `finalizarEvaluacion`, `emitirOrdenMerito`, `tiempoAgotado`: varias escrituras sin atomicidad.
- **Corrección:** `@Transactional` en los métodos públicos de los gestores que escriben (y `readOnly = true` en los de lectura).

### 1.5 ✅ CU025: la clave puede no tener letras y dígitos
[GestorEvaluacion.java:751](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorEvaluacion.java:751) sortea 8 caracteres de un alfabeto mixto, pero **no garantiza** que haya al menos una letra y al menos un dígito, como exige el requerimiento especial (*"deberán contener letras y dígitos"*). Con 24 letras y 8 dígitos, la clave sale sin dígitos aproximadamente 1 de cada 10 veces.
- **Corrección:** forzar al menos una letra y un dígito y mezclar. Agregar un test que genere 10.000 claves y verifique la regla.

### 1.6 ✅ CU026/CU028: "Último ingreso" queda pisado con la fecha del cambio de estado
`tiempoAgotado` ([GestorEvaluacion.java:616](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorEvaluacion.java:616)) guarda la fecha y hora del paso a "Incompleto" o "Sin Contestar" en `ultimo_ingreso`. El CU026 (1.A.1 y 1.B.1) y el CU032 piden registrar **la fecha y hora del cambio de estado**, y el CU028 muestra "Último ingreso" para los incompletos. Hoy el reporte muestra como último ingreso un momento en que el candidato **no ingresó**.
- **Corrección:** agregar la columna `fecha_cambio_estado` (o una tabla de historial de estados) y no tocar `ultimo_ingreso`.

### 1.7 🟡 CU023: falta el registro de auditoría (resuelto en parte)
El requerimiento especial del CU023 dice: *"Se debe generar un registro de auditoría indicando el usuario que eliminó la pregunta y fecha y hora de dicha eliminación"*. No existe tabla de auditoría ni usuario autenticado. Lo mismo exigen las bajas de puestos, competencias, factores y opciones (CU011, CU015, CU019, CU031). Depende de CU001 (sección 6).

---

## 2. 🟠 Diferencias con la especificación en los CU implementados

### CU020 – Gestionar Preguntas
- ✅ El botón **Modificar** abre el CU022, que ya está implementado. Además, el alta (CU021) se abre sólo con el botón **Nuevo**: el menú lateral ya no tiene una entrada aparte.
- 🟡 Precondición *"Las opciones de respuestas deben haber sido previamente cargadas"*: no se controla. Si no hay opciones, la pantalla debería avisarlo y no permitir **Nuevo**.

### CU021 – Dar de alta Pregunta
- ✅ **2.B (longitudes):** *resuelto: `validarDatosAlta` junta todas las omisiones y longitudes en un mensaje, igual que el CU022. El Nombre admite 100 caracteres, como en el TP1.* Antes, el servidor cortaba en el **primer** campo largo con `throw` ([GestorPregunta.java:295-305](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorPregunta.java:295)). El CU pide detallar **TODOS** los campos excedidos. Además mezcla las omisiones (que sí acumula) con las longitudes (que no). La validación del frontend sí acumula, pero el servidor es la última barrera y tiene que cumplir lo mismo.
- ⚪ **2.C (duplicado):** *se mantiene: el diagrama de secuencia del CU021 define el mensaje genérico y que la pantalla "clarifica cuál es la validación no superada" marcando los campos; cambiarlo sería apartarse del diseño.* El mensaje dice *"mismo nombre o enunciado"* ([GestorPregunta.java:180](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorPregunta.java:180)). El CU pide *"clarificando cuál es la validación no superada"*: hay que decir si chocó el **nombre**, el **texto** o los dos.
- 🟡 El frontend detecta el duplicado **buscando un texto con una regex** dentro del mensaje de error ([UI_AltaPregunta.tsx:124](frontend/src/components/screens/UI_AltaPregunta.tsx:124)). Si alguien cambia el mensaje, se rompe. Conviene devolver un código de error o el campo en un `ErrorDTO` (ver 4.3).
- ✅ *Resuelto: el mensaje y los botones SI y NO siguen el texto del CU, en la aplicación y en el prototipo.* Antes, el mensaje de éxito era *"La pregunta X se ha creado correctamente."*. El CU dice *"La Pregunta Nombre Pregunta se ha creado correctamente ¿Desea cargar otra?"* con botones **SI** y **NO**; hoy los botones dicen "Sí" y "No". Es menor, pero algunos docentes lo marcan.

### CU023 – Dar de baja Pregunta
- ✅ *Resuelto: los textos de confirmación y de éxito son los del CU.* Antes, el texto de confirmación era *"¿Desea eliminar la pregunta X?"* con "Cancelar"/"Eliminar" ([UI_GestionPreguntas.tsx:85](frontend/src/components/screens/UI_GestionPreguntas.tsx:85)). El CU especifica: *"Los datos de la pregunta X serán eliminados del sistema"* con **ELIMINAR** y **CANCELAR**, y después *"Los datos de la pregunta X han sido eliminados del sistema."*. El servidor responde *"La pregunta ha sido eliminada…"*, sin el nombre.
- 🟡 Auditoría: resuelta en parte (1.7).
- 🟠 No se controla si la pregunta está en uso en cuestionarios activos o en proceso (ver 1.3).

### CU025 – Evaluar Candidatos
- 🟠 **Modelo de "Evaluación":** hoy se crea **una evaluación por candidato** (`evaluacion.id_candidato`). En el CU028 el consultor *"selecciona para qué evaluación/es se decide emitir el orden de mérito o la opción TODAS"*, lo que supone que una evaluación agrupa a los candidatos evaluados juntos en un CU025. Por eso, en la pantalla del CU028 hoy se eligen **candidatos**, no evaluaciones. Hay que revisar contra el diagrama de clases y el DER: si en el diseño `Evaluacion` tiene muchos cuestionarios, el código no respeta el diseño (regla 10).
- 🟠 **Paso 11:** el CU muestra la lista con la **Clave de ingreso** *antes* de "Finalizar"; el paso 13 es *"guarda la información"*. Hoy las claves se generan y se guardan recién al presionar **Finalizar**. Se puede justificar, pero hay que **documentarlo** como decisión de diseño o generar las claves en memoria antes y persistir en Finalizar.
- 🟠 **Exportación a Excel:** el cliente **reenvía al servidor la lista con las claves** y el servidor arma el Excel con lo que le llega ([EvaluacionController.java:127](api/src/main/java/ar/edu/utn/frsf/capitalhumano/controller/EvaluacionController.java:127)). El servidor no debería confiar en datos del cliente: el Excel tiene que salir de la base, a partir del id de la evaluación.
- ✅ **Nombre del archivo:** *resuelto: se quitan los acentos con `Normalizer` ("Función" queda "Funcion").* Antes, `replaceAll("[^a-zA-Z0-9_-]", "_")` convierte "Analista Programador" en `Analista_Programador` y "Función" en `Funci_n`. El formato pedido es `aaaa-mm-dd-hh-mm-NombreFunción.xls`. Conviene normalizar los acentos (`Normalizer`) en lugar de reemplazarlos por guiones bajos.
- ✅ *Resuelto en parte: `iniciarEvaluacion` rechaza una empresa distinta de la del puesto. La columna redundante sigue.* Se recibe `idEmpresa` por separado del puesto y **no se validaba que fuera la empresa del puesto**: se puede crear una evaluación del puesto X de la empresa A asignada a la empresa B. Además `evaluacion.id_empresa` es redundante con `puesto.id_empresa` (desnormalización sin justificar).
- 🟡 La clave se guarda **en texto plano y en dos lugares** (`candidato.clave_ingreso` y `cuestionario.clave_ingreso`). Sobra la de `candidato`. Para sumar: guardarla hasheada (BCrypt) y mostrarla en claro sólo al generarla y exportarla.
- 🟡 No se controla que la clave sea única entre los cuestionarios vigentes.

### CU026 – Completar Cuestionario
- 🔴 1.1, 1.2, 1.3 y 1.6.
- ✅ **6.A** (*resuelto con 1.1: el mensaje dice qué preguntas faltan*): el CU pide *"un mensaje de error indicando **qué** preguntas no han sido respondidas"*. El servidor sólo devuelve la **cantidad** ([GestorEvaluacion.java:542](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorEvaluacion.java:542)). El frontend las resalta, pero el mensaje también dice sólo la cantidad ([UI_CuestionarioPreguntas.tsx:46](frontend/src/components/screens/UI_CuestionarioPreguntas.tsx:46)). Hay que decir *"Faltan responder las preguntas 2 y 3"*.
- 🟠 **Tiempo límite:** el corte por tiempo depende del **reloj del navegador** ([UI_CuestionarioPreguntas.tsx:67](frontend/src/components/screens/UI_CuestionarioPreguntas.tsx:67)). Si el candidato cierra la pestaña, el cuestionario sigue "En Proceso" hasta que vuelva a entrar, y en el orden de mérito figura como "En Proceso" cuando en realidad venció. Esto lo resuelve el **CU032** (sección 6).
- 🟡 Si entre el CU025 y el CU026 se borró una pregunta y un factor quedó con menos de 2, `validarCompetenciasEvaluables` tira excepción y **el candidato no puede responder nunca**, sin que nadie se entere. Otra consecuencia de no congelar el modelo (1.3).
- 🟡 Doble clic o dos pestañas en "Aceptar instrucciones" pueden armar el cuestionario dos veces (no hay bloqueo optimista ni transacción).
- 🟡 La autenticación no tiene límite de intentos: la clave de 8 caracteres se puede atacar por fuerza bruta.

### CU028 – Emitir Orden de Mérito
- ✅ *Resuelto: ahora cuenta candidatos distintos.* La columna **"Candidatos"** del paso 4 contaba **evaluaciones**, no candidatos distintos ([GestorOrdenMerito.java:116](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorOrdenMerito.java:116)). Un candidato evaluado dos veces para el mismo puesto se cuenta dos veces.
- 🟠 El **emisor** se guarda como `"CONSULTOR"` fijo ([GestorOrdenMerito.java:251](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorOrdenMerito.java:251)). Tiene que ser el usuario autenticado (CU001).
- 🟠 Los estados del reporte pueden estar **desactualizados** porque no existe el CU032 (ver CU026).
- ✅ *Resuelto: sale de la orden guardada.* La fecha de emisión del DTO salía de `LocalDate.now()` y no de la orden guardada ([GestorOrdenMerito.java:344](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorOrdenMerito.java:344)).
- 🟡 Consultas N+1: por cada puesto se consultan todas las evaluaciones dos veces, y por cada evaluación seleccionada se hace un `buscarPorId` que a su vez carga cuestionario, preguntas e ítems. Con datos reales se nota.
- 🟡 Falta documentar el **criterio del puntaje total** (promedio simple de las competencias). El enunciado define cómo se calcula cada competencia, pero no el total por el que se ordena. Es una decisión de diseño y tiene que estar escrita.

### Requerimientos especiales comunes (CU001, 021, 022, 026, 028 y los ABM)
- 🟡 **Mayúsculas:** en el frontend se resuelve con `text-transform: uppercase` y `toUpperCase()` en algunos campos, y en el servidor sólo en `altaPregunta`. Hay que garantizarlo **en el servidor** para todo literal de todos los CU (filtros de búsqueda incluidos).
- 🟡 **Shift+Tab y Enter:** el navegador lo resuelve solo si el orden del DOM es el correcto y no hay `tabIndex` raros. Conviene **verificarlo pantalla por pantalla** y dejarlo dicho en la documentación (*"se cumple por el comportamiento estándar de HTML"*), porque el docente lo va a probar.

---

## 3. 🟠 Base de datos

1. **Faltan tablas** para los CU nuevos: `usuario` o `consultor` (CU001), `auditoria` (bajas de CU011, 015, 019, 023, 031) y `log_proceso` (requerimiento especial del CU032: fecha, hora y acción de inicio o fin).
2. **Faltan columnas** que el enunciado pide en los CU que hay que implementar:
   - `candidato`: `nro_candidato` (clave del CSV del CU006, distinta del id interno), `fecha_nacimiento`, `genero` (H/M), `nacionalidad`, `escolaridad` y `eliminado`. Hoy el "Nro candidato" es el `id_candidato` autogenerado.
   - `competencia`: `codigo` (único), `descripcion` y `eliminado`. El CU007 exporta "Código Competencia".
   - `factor`: `codigo`, `descripcion`, `nro_orden` (único por competencia, flujo 2.C del CU017) y `eliminado`.
   - `opcion_respuesta`: `eliminado`.
   - `cuestionario`: `fecha_cambio_estado` (ver 1.6).
3. **Comparar contra el DER del TP4.** Si el DER ya tenía estas columnas, el esquema actual **no respeta el diseño**. Si no las tenía, hay que actualizar el DER y decirlo en la documentación.
4. **Los estados son `VARCHAR` sin `CHECK`**: nada impide un `'completo'` en minúscula o un `'Terminado'`. Agregar `CHECK (estado IN ('Activo','En Proceso','Completo','Incompleto','Sin Contestar'))` o usar un `ENUM`. En Java, reemplazar los strings literales por un `enum EstadoCuestionario`.
5. Estado **duplicado** en `evaluacion.estado` y `cuestionario.estado`: dos fuentes de verdad. Si se mantienen las dos, justificarlo.
6. **Faltan índices** sobre las claves foráneas (PostgreSQL no los crea solo): `evaluacion(id_candidato)`, `evaluacion(codigo_puesto)`, `factor(id_competencia)`, `pregunta(id_factor)`, `cuestionario_pregunta(id_pregunta)`.
7. `factor.nombre` no es único dentro de su competencia.
8. `orden_merito` guarda `fecha_emision` y `hora_emision` separadas: alcanza con un solo `TIMESTAMP`.
9. El script hace `DROP TABLE … CASCADE` al principio. Para un entregable está bien, pero aclararlo en el README ("borra todo").

---

## 4. 🟡 Diseño y calidad de código

1. **Singleton decorativo.** Cada gestor es un `@Service` de Spring (que ya es singleton) y además guarda `this` en un `static` desde `@PostConstruct`. `getInstancia()` no se usa en ningún lado. Un docente de Diseño lo va a preguntar en el coloquio: o se justifica (*"el diagrama de clases usa Singleton; Spring nos da la instancia única por inyección, y `getInstancia()` existe por fidelidad al diseño"*) o se saca de los diagramas y se explica que el contenedor IoC cumple ese rol.
2. **`DAOFactory` también es redundante con Spring.** Misma discusión: dejarlo, pero saber defenderlo.
3. **Errores HTTP.** Toda `NegocioException` sale como **400**, incluso "no se encontró la pregunta" (tendría que ser 404) o "ya existe" (409). El handler genérico devuelve `ex.getMessage()` con **500** ([GlobalExceptionHandler.java:54](api/src/main/java/ar/edu/utn/frsf/capitalhumano/exception/GlobalExceptionHandler.java:54)), lo que filtra detalles internos (SQL, nombres de tablas) al cliente. Conviene un `ErrorDTO` con código, mensaje y **lista de errores por campo**, que resuelve también el 2.B del CU021 y el acople por regex del frontend.
4. **Validación de entrada.** Está la dependencia `spring-boot-starter-validation`, pero no hay `@Valid`, `@NotBlank` ni `@Size` en ningún DTO.
5. **Estados como strings** (`"En Proceso"`, `"Completo"`…) repetidos en gestores, DAO y frontend. Hay que usar un `enum`.
6. ✅ **Código muerto** (*resuelto: `hayPreguntasSinResponder` se usa como control del 1.1; `puestoTieneEvaluaciones`, `autenticarCandidatoPorClave`, `obtenerCandidatosEvaluados` y `CandidatoDAO.buscarPorClaveIngreso` se borraron porque no figuran en los diagramas de secuencia corregidos*): `GestorEvaluacion.hayPreguntasSinResponder` ([GestorEvaluacion.java:636](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorEvaluacion.java:636)), `GestorOrdenMerito.puestoTieneEvaluaciones` ([GestorOrdenMerito.java:142](api/src/main/java/ar/edu/utn/frsf/capitalhumano/gestor/GestorOrdenMerito.java:142)), `autenticarCandidatoPorClave` y `obtenerCandidatosEvaluados`. Si están en los diagramas de secuencia, hay que **usarlos** (por ejemplo, `hayPreguntasSinResponder` como control al finalizar, 1.1). Si no están, hay que borrarlos.
7. **`DELETE` + `INSERT` de todo el cuestionario** en cada bloque: además del riesgo de 1.4, reescribe N filas para guardar 3. Insertar sólo las respuestas nuevas.
8. **`Date` y `LocalDateTime` mezclados** (`Evaluacion.fechaFinalizacion` es `java.util.Date`; el resto usa `java.time`). Unificar en `java.time`.
9. **Credenciales fijas** en `application.properties` (`postgres/postgres`). Pasarlas a variables de entorno (`${DB_USER:postgres}`).
10. **Logging:** no hay un solo log. Agregar SLF4J en el handler de errores y en las operaciones de negocio (alta, baja, inicio de evaluación). El CU032 lo va a necesitar igual.

---

## 5. 🟡 Tests

1. ✅ *Resuelto: `ResultadoCompetenciaTest` cubre el algoritmo (3) del CU026 con un factor, varios factores, el límite del requerido, el redondeo y las respuestas faltantes.* **El algoritmo de puntaje no tenía tests.** `ResultadoCompetencia.calcular()` tiene **0 de 48** líneas cubiertas, y es la regla de negocio más importante del sistema (observación 3 del CU026: suma de ponderaciones por factor ÷ 2 y promedio por competencia). Hay que testearlo con casos a mano: un factor, varios factores, un factor sin respuestas, la competencia en el límite del puntaje requerido y el redondeo.
2. Tests que **reproduzcan los defectos de la sección 1** antes de corregirlos: bloque salteado, bloque reenviado, clave sin dígitos y pregunta borrada a mitad del cuestionario.
3. **Tests de integración de los DAO** contra PostgreSQL (Testcontainers o la base local con el perfil `integracion` que ya existe). Hoy los DAO tienen 0 %, y ahí están los bugs 1.3 y 1.4.
4. **Tests de los controladores** con `@WebMvcTest` y MockMvc: códigos HTTP, formato del error y validaciones.
5. Los gestores nuevos (Puesto, Competencia, Factor, Opción, Candidato, Reporte comparativo, Exportación, Finalizar cuestionarios, Autenticación) necesitan **la misma vara**: 80 % o más de cobertura.
6. 🟢 El frontend no tiene tests. Con Vitest y Testing Library sobre las validaciones de `UI_AltaPregunta` y el wizard del cuestionario ya alcanza para mostrar.

---

## 6. ⚪ CU de otras etapas (fuera del alcance de la etapa 8)

> La etapa 8 pide implementar sólo los CU con diagrama de secuencia de las etapas 5 y 6. Esta sección queda como
> referencia por si la cátedra amplía el alcance. El CU022 ya está implementado.

Para cada uno: pantalla `UI_*`, gestor, DAO, DTO, endpoints, tests y **diagrama de secuencia** (o al menos actualizar el diagrama de clases), para no violar la regla 10.

### CU001 – Autenticar usuario · *hacerlo primero: es precondición de todo*
- Pantalla inicial con **dos tipos de acceso**: "Ingresar como usuario consultor" y "Realizar cuestionario". Desde cualquier paso se tiene que poder volver a elegir.
- **Consultor:** usuario (máximo 15 caracteres, siempre en mayúsculas) y contraseña (máximo 20, con asteriscos). El enunciado dice que se valida **contra el LDAP de la organización**.
  - Mínimo aceptable: tabla `usuario` con la contraseña **hasheada (BCrypt)**, presentada como "simulación del LDAP" y documentada así.
  - 🟢 Para sumar: LDAP embebido de verdad (UnboundID con `spring-security-ldap` y un `.ldif` de prueba). Es poco código y cumple el enunciado al pie de la letra.
- Error: *"El usuario o la contraseña no son válidos"*, y se blanquean los campos.
- **Candidato:** tipo y número de documento más clave (ya existe en `autenticarCandidato`). Mensaje exacto: *"Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"*, y se blanquean los campos.
- **Autorización por perfil:** proteger **todas** las rutas del consultor en la API (Spring Security con sesión o JWT) y en el frontend (middleware de Next.js). El candidato sólo accede a su cuestionario (resuelve 1.2).
- Botón **Salir** en todos los flujos.

### CU006 – Importar Candidatos
- Subir un CSV separado por `;` con encabezado y las columnas Nro candidato, Apellido, Nombre, Nro documento, Tipo documento (DNI/LE/LC/PP), Fecha de nacimiento (aaaa-mm-dd), Género (H/M), Nacionalidad, Email, Escolaridad y Eliminado (True/False).
- La clave es el **Nro candidato**: si no existe se crea, si existe se actualiza, y si viene `Eliminado=True` se da de baja lógica.
- Al terminar, mostrar la estadística: **creados, actualizados y eliminados**.
- Mostrar un **reloj o barra de progreso** durante la importación (requerimiento especial).
- Hay que definir qué pasa con las filas inválidas (tipo de documento fuera de dominio, fecha mal formada, género distinto de H/M): rechazar todo el archivo o informar fila por fila. Hay que documentarlo.
- Requiere las columnas nuevas de `candidato` (sección 3).
- Todo en **una transacción**.

### CU007 – Exportar Resultados
- Filtros: nombre de función, empresa y fecha de finalización desde/hasta, con **al menos uno** obligatorio.
- Grilla de candidatos evaluados (sólo cuestionario "Completo") y botón **Exportar**. Si no se seleccionó una función, mostrar un mensaje (6.A).
- CSV separado por `;` con encabezado y las columnas Nro candidato, Apellido, Nombre, Tipo documento, Nro documento, **Código Competencia**, Resultado, Nombre puesto, Código puesto y Fecha finalización (**una fila por competencia**).
- Nombre del archivo: `aaaa-mm-dd-hh-mm-Empresa-NombreFunción.csv`.

### CU008 a CU011 – Puestos (Gestionar, Alta, Modificar, Baja)
- Alta: código, nombre, descripción, empresa y **características del puesto** (competencias con su ponderación requerida). Validar todas las omisiones juntas y que el código o el nombre no estén repetidos. Mensaje *"El puesto X se ha creado correctamente ¿Desea cargar otro?"* con SI y NO.
- Baja: **sólo si no tiene evaluaciones asociadas**. Si las tiene: *"El puesto X está siendo usado en la base de datos y no puede eliminarse"*. La baja es lógica y se audita.
- Modificar: revisar en el enunciado qué campos quedan de sólo lectura y qué pasa con las evaluaciones existentes si cambian las ponderaciones (otra vez, congelar el modelo).
- 🟢 El alcance dice *"Gestión de puestos o funciones. Creación con GenAI"*. Aunque el CU033 quede simulado, se puede ofrecer una sugerencia de características para el puesto con la misma infraestructura.

### CU012 a CU015 – Competencias
- Alta: código, nombre y descripción, con código y nombre únicos.
- Baja: **sólo si no tiene factores y no está asociada a un puesto**. Si no se puede: *"La competencia X está siendo usada en la base de datos y no puede eliminarse"*. Baja lógica y auditoría.

### CU016 a CU019 – Factores
- Alta: código, nombre, descripción, competencia (selección) y **número de orden** (selección), con código y nombre únicos y **número de orden único dentro de la competencia** (2.C).
- Baja con control de uso (que no tenga preguntas) y auditoría.

### CU022 – Modificar Pregunta
- Competencia y factor de **sólo lectura**. Editables: nombre, pregunta, descripción y opción de respuesta, con la grilla de ponderaciones editable.
- Mismas validaciones que el alta (todas las omisiones juntas, longitudes y duplicado **excluyendo la propia pregunta**). Si hay duplicado, volver con **foco en el campo Nombre** (2.C.2).
- Mensaje: *"La operación ha culminado con éxito"*.
- **No tiene que alterar cuestionarios ya armados** (1.3).

### CU024 y CU029 a CU031 – Opciones de Respuesta
- Alta: nombre, descripción y lista de opciones (orden de visualización y descripción).
- Validaciones: nombre único (2.B), **orden de visualización consecutivo** (2.C) y **ninguna descripción repetida** dentro de la opción (2.D).
- Baja con control de uso (que ninguna pregunta la use) y auditoría.

### CU027 – Emitir Reporte Comparativo
- Búsqueda de funciones por nombre y empresa.
- Lista de candidatos evaluados (cuestionario "Completo") con apellido, nombre, tipo y número de documento, número de candidato y fecha de finalización.
- Elegir un candidato y **Comparar**. Si no se eligió ninguno, mostrar un mensaje (6.A).
- **Grilla más gráfico** de lo requerido contra lo obtenido por competencia. El gráfico es obligatorio: un gráfico de barras agrupadas o de radar. `ResultadoComparativoDTO` ya existe y hoy no se usa.
- **Imprimir** el reporte con el gráfico y la tabla (hoja de estilos `@media print`).
- El diagrama de clases ya tiene `GestorReporteComparativo`, así que **hay que implementarlo con ese nombre**.

### CU032 – Finalizar cuestionarios (proceso del sistema)
- Tarea programada (`@Scheduled` con `@EnableScheduling`) cada N minutos (parámetro en `configuracion.properties`):
  1. Los cuestionarios **En Proceso** que superaron el tiempo máximo pasan a **Incompleto**, con fecha y hora del cambio.
  2. Los cuestionarios **Activos** que superaron el plazo pasan a **Sin Contestar**, con fecha y hora del cambio.
- **Registro de ejecución** con fecha, hora y acción (inicio o fin) en la tabla `log_proceso` (requerimiento especial).
- Resuelve los estados desactualizados del CU028 y el problema del reloj del navegador del CU026.
- Reusar la lógica de `tiempoAgotado` en lugar de duplicarla.

---

## 7. 🔴 Documentación y entrega

1. ✅ Commitear el TP8 (PDF y Word) y las fuentes de sus diagramas.
2. Mergear `docs/correcciones-entrega-final` a `main` con un PR (lo hace el grupo): el TP8 cita el repositorio y `main` no tiene la versión final.
3. **Actualizar el TP8** cuando entren los CU nuevos: tabla de alcance (sección 2), correspondencia diseño ↔ código (sección 5), API REST (sección 11), DER con las tablas y columnas nuevas, y diagramas de secuencia de los CU nuevos.
4. **Sección de decisiones de diseño** en el TP8 o en el README, con todo lo que el enunciado deja abierto: puntaje total = promedio de competencias, persistencia de la evaluación en Finalizar, LDAP simulado, Singleton con Spring, snapshot del modelo y formato de errores. Un docente valora mucho que las decisiones estén escritas y no tener que adivinarlas.
5. Verificar que el **diagrama de clases final** tenga los métodos reales (pendiente del DEATHNOTE): `responderBloque`, `prepararIngresoCuestionario`, `armarCuestionario`, `emitirOrdenMerito`, `existeDuplicada`, `contarPorFactor`, `generarClaveAleatoria`, `ResultadoEvaluacionDAO` y `OrdenMeritoDAO`.
6. Generar el **JavaDoc** (`./mvnw javadoc:javadoc`; el plugin ya está configurado) y adjuntarlo.
7. Armar el **zip** `TP8_Caraballo_Causero_Diaz_Faccioli` con la misma convención que las entregas anteriores.
8. 🟡 **Historial de git:** 18 commits de un integrante y 4 de otro. Si en el coloquio preguntan quién hizo qué, el historial no muestra trabajo grupal. Que cada integrante commitee lo que desarrolla de acá en adelante (por ejemplo, un ABM cada uno).
9. 🟡 El `seed_datos.sql` tiene que alcanzar para **demostrar cada flujo alternativo** de cada CU: competencia no evaluable, candidato con cuestionario activo, cuestionario vencido, puesto sin evaluaciones, puesto en uso que no se puede borrar, etc. Hay que documentar en el README qué dato prueba qué flujo.

---

## 8. 🟢 Lo que suma nota

- **Fidelidad textual a los CU:** usar los mensajes **exactos** del enunciado en todos lados. Es lo primero que se compara al corregir.
- **Snapshot del modelo en el cuestionario** (1.3), explicado en la documentación como cumplimiento del requerimiento especial del CU025. Muestra que el grupo leyó el enunciado a fondo.
- **LDAP embebido real** para el CU001 en lugar de una tabla.
- **Gráfico del CU027** bien hecho (barras agrupadas de requerido contra obtenido, con una línea de umbral) e impresión prolija.
- **Swagger** con ejemplos de request y response en cada endpoint (ya está springdoc; falta enriquecerlo).
- **Docker Compose** (PostgreSQL, API y frontend) para que el docente lo levante con un solo comando, además del script de PowerShell.
- **CI en GitHub Actions** que corra `mvnw test` y `tsc` en cada push, con un badge en el README.
- **Tests de integración** con Testcontainers.
- **Accesibilidad:** foco visible, `aria-label` y navegación completa con teclado (el enunciado ya exige Shift+Tab y Enter, así que es coherente).
- **Diagrama de despliegue actualizado** si se agrega Docker o LDAP.
- **Video corto** (3 a 5 minutos) recorriendo cada CU, para respaldar el "programa funcionando" si el coloquio es virtual.

---

## 9. Orden de trabajo sugerido

1. **Sección 1** (defectos 1.1 a 1.6): son bugs de lo que ya se entregó y un docente los encuentra probando.
2. **CU001 + seguridad + auditoría** (1.2, 1.7): desbloquea emisor, auditoría y permisos de todo lo demás.
3. **Cambios de esquema** (sección 3) de una sola vez, actualizando el DER.
4. **ABM** en este orden: Competencias → Factores → Opciones de respuesta → Puestos → CU022. Se repite el patrón, así que conviene repartirlos entre los integrantes.
5. **CU032** (scheduler) → **CU027** (reporte con gráfico) → **CU006/CU007** (CSV).
6. **Tests** de todo lo nuevo, más el de `ResultadoCompetencia`.
7. **Documentación** (sección 7), y recién después el PR a `main` y el zip.
