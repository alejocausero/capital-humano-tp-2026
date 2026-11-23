# TP_Disenio

# Capit@l Humano — Sistema de Gestión de Capital Humano

Aplicación web desarrollada para el Trabajo Práctico de **Desarrollo de Software 2026** (UTN FRSF), estructurada bajo una arquitectura web de tres capas: interfaz web (frontend en Next.js en desarrollo), API REST en **Java + Spring Boot** (`/api`) y persistencia relacional en **PostgreSQL** (`/db`)[cite: 20, 21, 24].

## Estado del repositorio (Primer Commit)

En esta etapa inicial se encuentra implementado y versionado en el repositorio:

- **Base de datos (`db/`):**
  - `db/esquema_capital.sql`: definición del esquema relacional de **18 tablas** de la base `capital_humano` (`empresa`, `puesto`, `caracteristica_puesto`, `competencia`, `factor`, `opcion_respuesta`, `item_respuesta`, `pregunta`, `pregunta_item_ponderacion`, `candidato`, `evaluacion`, `cuestionario`, `cuestionario_pregunta`, `respuesta_completada`, `resultado_evaluacion`, `resultado_competencia`, `orden_merito` y `orden_merito_detalle`).
  - `db/seed_datos.sql`: script de población inicial con datos paramétricos y de prueba para validar los casos de uso.
- **Backend API REST (`api/`):**
  - Organización por capas independientes: `controller`, `gestor`, `dto`, `model`, `dao`, `dao.impl`, `exception` y `config`.
  - Persistencia relacional mediante `JdbcTemplate` aplicando el patrón **DAO** y `DAOFactory`.
  - Lógica de negocio implementada en los gestores (`GestorCompetencia`, `GestorPregunta`, `GestorCandidato`, `GestorPuesto`, `GestorEvaluacion` y `GestorOrdenMerito`) para los casos de uso **CU020**, **CU021**, **CU025**, **CU026** y **CU028** (incluyendo generación de claves de 8 caracteres, exportación a Excel `.xls`, armado de cuestionarios por bloques, cálculo de puntajes por factor/competencia y emisión de orden de mérito).
  - Manejo centralizado de excepciones (`NegocioException` y `GlobalExceptionHandler`), configuración **CORS** para clientes locales y documentación interactiva con **Swagger UI**.

- **Frontend (`frontend/`):** aplicación **Next.js + TypeScript** que consume la API REST (despliegue en Node.js, según el diagrama de despliegue).
  - `src/dto` y `src/model`: tipos TypeScript espejo de los DTO y entidades de catálogo del backend.
  - `src/services`: `ApiClient` (cliente HTTP único), un servicio por controlador (`CatalogoService`, `PreguntaService`, `EvaluacionService`, `OrdenMeritoService`) y `ServiceFactory`.
  - `src/components/screens`: pantallas con el nombre de su clase en los diagramas de secuencia (`UI_GestionPreguntas`, `UI_AltaPregunta`, `UI_EvaluarCandidatos`, `UI_SeleccionFuncionEmpresa`, `UI_ListaCandidatosParaEvaluar`, `UI_CuestionarioInstrucciones`, `UI_CuestionarioPreguntas`, `UI_EmitirOrdenMerito`, `UI_ResultadoOrdenMerito`).

- **Tests (`test/`):** 85 pruebas unitarias con JUnit 5 y Mockito sobre `GestorPregunta`, `GestorEvaluacion` y `GestorOrdenMerito` (cobertura de líneas de alrededor del 98 % en cada uno). Los DAO se reemplazan por mocks, así que no necesitan la base de datos. Se corren desde `api` con `mvnw test`; el reporte de cobertura (JaCoCo) queda en `api/target/site/jacoco/index.html`.

---

## Patrones de diseño implementados

- **DAO (Data Access Object):** desacopla las consultas SQL (`JdbcTemplate`) de la lógica de negocio a través de interfaces `*DAO` y sus implementaciones `*DAOImpl`[cite: 20].
- **Factory / Factory Method (`DAOFactory`):** centraliza la provisión de las instancias DAO a los gestores[cite: 24].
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

## Ejecución local

### 1. Base de datos (PostgreSQL) en IntelliJ

1. Conexión y creación de la base en IntelliJ
Servicio activo y puerto: abre windows + R y escribe services.msc y verifica que el servicio de PostgreSQL esté corriendo y confirma su puerto (5432 o el configurado en postgresql.conf, por ejemplo 5433).

Conexión inicial: En el panel Database de IntelliJ, conéctate primero a la base postgres (localhost, usuario postgres y tu contraseña) y ejecuta:
CREATE DATABASE capital_humano;

Visibilidad del esquema: Haz clic en el contador de esquemas a la derecha de capital_humano (0 of 3) y marca public para ver la base en el árbol.

2. Carga de tablas y datos (db/)
Abre db/esquema_capital.sql, verifica que el selector de esquema en la esquina superior derecha del editor apunte a capital_humano.public (no a postgres.public),
<img width="1446" height="57" alt="image" src="https://github.com/user-attachments/assets/0084ed70-1c01-41a8-ab2f-a6492993f8e5" />
selecciona todo (Ctrl + A) y ejecútalo (Ctrl + Enter) para crear las 18 tablas.

Abre db/seed_datos.sql, confirma que siga apuntando a capital_humano.public y ejecútalo (Ctrl + A → Ctrl + Enter) para cargar los datos iniciales.

Pulsa Refresh en el panel Database para comprobar las tablas creadas.

3. Arranque de Spring Boot y acceso a Swagger UI
Revisa que api/src/main/resources/application.properties tenga el puerto, nombre de base (capital_humano), usuario y contraseña correctos.

Ejecuta CapitalHumanoApplication desde IntelliJ (botón verde Run) y espera ver Started CapitalHumanoApplication en la consola.

Abre en tu navegador http://localhost:8080/swagger-ui.html y prueba por ejemplo GET /api/catalogos/empresas para confirmar que responde 200 con los datos cargados.
