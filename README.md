# Capit@l Humano — Sistema de Gestión de Capital Humano

Trabajo Práctico de **Diseño de Sistemas 2026** (UTN FRSF): gestión de evaluaciones de perfiles.
Integrantes: Caraballo Lucas, Causero Alejo, Diaz Daniela y Faccioli Dafne.

Aplicación web en tres capas: interfaz web en **Next.js** (`/frontend`), API REST en **Java + Spring Boot** (`/api`) y persistencia relacional en **PostgreSQL** (`/db`).

## Contenido del repositorio

- **Base de datos (`db/`):**
  - `db/esquema_capital.sql`: definición del esquema relacional de **18 tablas** de la base `capital_humano` (`empresa`, `puesto`, `caracteristica_puesto`, `competencia`, `factor`, `opcion_respuesta`, `item_respuesta`, `pregunta`, `pregunta_item_ponderacion`, `candidato`, `evaluacion`, `cuestionario`, `cuestionario_pregunta`, `respuesta_completada`, `resultado_evaluacion`, `resultado_competencia`, `orden_merito` y `orden_merito_detalle`).
  - `db/seed_datos.sql`: script de población inicial con datos paramétricos y de prueba para validar los casos de uso.
- **Backend API REST (`api/`):**
  - Organización por capas independientes: `controller`, `gestor`, `dto`, `model`, `dao`, `dao.impl`, `exception` y `config`.
  - Persistencia relacional mediante `JdbcTemplate` aplicando el patrón **DAO** y `DAOFactory`.
  - Lógica de negocio implementada en los gestores (`GestorCompetencia`, `GestorPregunta`, `GestorCandidato`, `GestorPuesto`, `GestorEvaluacion` y `GestorOrdenMerito`) para los casos de uso **CU020** (gestionar preguntas), **CU021** (alta de pregunta), **CU023** (baja de pregunta), **CU025** (evaluar candidatos), **CU026** (completar cuestionario), **CU028** (emitir orden de mérito) y **CU033** (generar pregunta con IA, simulada). Incluye la generación de claves de 8 caracteres, la exportación a Excel `.xls`, el armado de cuestionarios por bloques, el cálculo de puntajes por factor y competencia y la emisión del orden de mérito.
  - Manejo centralizado de excepciones (`NegocioException` y `GlobalExceptionHandler`), configuración **CORS** para clientes locales y documentación interactiva con **Swagger UI**.
- **Frontend (`frontend/`):** aplicación **Next.js + TypeScript** que consume la API REST (despliegue en Node.js, según el diagrama de despliegue).
  - `src/dto` y `src/model`: tipos TypeScript espejo de los DTO y entidades de catálogo del backend.
  - `src/services`: `ApiClient` (cliente HTTP único), un servicio por controlador (`CatalogoService`, `PreguntaService`, `EvaluacionService`, `OrdenMeritoService`) y `ServiceFactory`.
  - `src/components/screens`: pantallas con el nombre de su clase en los diagramas de secuencia (`UI_GestionPreguntas`, `UI_AltaPregunta`, `UI_EvaluarCandidatos`, `UI_SeleccionFuncionEmpresa`, `UI_ListaCandidatosParaEvaluar`, `UI_CuestionarioInstrucciones`, `UI_CuestionarioPreguntas`, `UI_EmitirOrdenMerito`, `UI_ResultadoOrdenMerito`).
- **Tests (`test/`):** 85 pruebas unitarias con JUnit 5 y Mockito sobre `GestorPregunta`, `GestorEvaluacion` y `GestorOrdenMerito` (cobertura de líneas de alrededor del 98 % en cada uno). Los DAO se reemplazan por mocks, así que no necesitan la base de datos. Se corren desde `api` con `mvnw test`; el reporte de cobertura (JaCoCo) queda en `api/target/site/jacoco/index.html`.
- **Documentación (`docs/`):** las entregas de cada etapa, el TP5 y el TP6 con los diagramas corregidos (`docs/TP5_corregido`, `docs/TP6_corregido`) y el prototipo offline de las pantallas (`docs/prototipo`).
- **Scripts (`scripts/`):** `iniciar-entorno.ps1`, que verifica los requisitos y levanta todo el sistema (ver *Inicio rápido*).

---

## Patrones de diseño implementados

- **DAO (Data Access Object):** desacopla las consultas SQL (`JdbcTemplate`) de la lógica de negocio a través de interfaces `*DAO` y sus implementaciones `*DAOImpl`.
- **Factory / Factory Method (`DAOFactory`):** centraliza la provisión de las instancias DAO a los gestores.
- **Singleton (`getInstancia()`):** expone una única instancia de cada gestor en coordinación con el contenedor de Spring.
- **DTO (Data Transfer Object):** aísla las entidades del modelo de dominio frente a los contratos de entrada y salida de la API REST.

En el frontend se aplican los mismos patrones:

- **DTO:** las pantallas trabajan con los tipos de `frontend/src/dto`, iguales a los DTO que devuelve la API.
- **Singleton (`getInstancia()`):** `ApiClient` y cada servicio tienen una única instancia.
- **Factory (`ServiceFactory`):** las pantallas obtienen los servicios desde la fábrica, igual que los gestores obtienen los DAO desde `DAOFactory`.

---

## Inicio rápido

Requisitos: Java 21+, Node.js 20+ y PostgreSQL en `localhost:5432` con usuario `postgres` / clave `postgres`. Desde la raíz del repo:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1
```

El script verifica los requisitos (si falta algo, lo avisa por consola), crea la base `capital_humano` con los datos de prueba si no existe, levanta la API en otra ventana (http://localhost:8080/api) y el frontend (http://localhost:3000), y abre el navegador. Con `-ResetDb` vuelve a cargar los datos de prueba. Los datos para probar cada flujo están en `docs/prototipo/README.md`.

---

## Ejecución manual (IntelliJ)

Si se prefiere levantar cada parte por separado:

### 1. Base de datos

1. Verificar que el servicio de PostgreSQL esté corriendo (`Windows + R` → `services.msc`) y anotar su puerto (5432 o el configurado en `postgresql.conf`).
2. En el panel **Database** de IntelliJ, conectarse a la base `postgres` (localhost, usuario `postgres` y su contraseña) y ejecutar:
   ```sql
   CREATE DATABASE capital_humano;
   ```
3. Hacer clic en el contador de esquemas a la derecha de `capital_humano` y marcar `public` para verla en el árbol.

### 2. Tablas y datos de prueba

1. Abrir `db/esquema_capital.sql` y comprobar que el selector de esquema, arriba a la derecha del editor, apunte a `capital_humano.public` (no a `postgres.public`):
   <img width="1446" height="57" alt="Selector de esquema de IntelliJ apuntando a capital_humano.public" src="https://github.com/user-attachments/assets/0084ed70-1c01-41a8-ab2f-a6492993f8e5" />
2. Seleccionar todo (`Ctrl + A`) y ejecutarlo (`Ctrl + Enter`) para crear las 18 tablas.
3. Hacer lo mismo con `db/seed_datos.sql` para cargar los datos de prueba.
4. Presionar **Refresh** en el panel Database para ver las tablas creadas.

### 3. API (Spring Boot)

1. Revisar que `api/src/main/resources/application.properties` tenga el puerto, la base (`capital_humano`), el usuario y la contraseña correctos.
2. Ejecutar `CapitalHumanoApplication` desde IntelliJ (botón **Run**) y esperar el mensaje `Started CapitalHumanoApplication` en la consola.
3. Abrir http://localhost:8080/swagger-ui.html y probar, por ejemplo, `GET /api/catalogos/empresas`: tiene que responder 200 con los datos cargados.

### 4. Frontend (Next.js)

Desde la carpeta `frontend`:

```powershell
npm install
npm run dev
```

Las pantallas quedan en http://localhost:3000. La URL de la API se toma de `NEXT_PUBLIC_API_URL` (por defecto `http://localhost:8080/api`).
