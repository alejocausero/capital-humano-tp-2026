# Prototipo de interfaces — Capit@l Humano

> **Versión conectada:** las pantallas reales son el frontend Next.js de la carpeta `frontend/`.
> Con el sistema levantado (`scripts/iniciar-entorno.ps1`) se abren en **http://localhost:3000** y trabajan contra la API y la base de datos.
> Los datos para probar de más abajo valen para las dos versiones.

`interfaces.html` es la versión offline de las mismas pantallas. Se abre con doble clic en cualquier navegador
y no necesita la API ni la base de datos: trabaja con los mismos datos de `db/seed_datos.sql`, cargados en memoria.
Lo que se hace en una pantalla impacta en las demás (por ejemplo, una clave generada al evaluar candidatos sirve
para ingresar al cuestionario). Al recargar la página vuelven los datos originales.

## Pantallas y casos de uso

| Menú | Caso de uso |
|---|---|
| Preguntas | CU020 – Gestionar preguntas. Desde ahí, el botón Nuevo abre el CU021 – Dar de alta pregunta (con Generar con IA, CU033) y Eliminar, el CU023 |
| Evaluar candidatos | CU025 – Evaluar a candidatos |
| Portal del candidato | CU026 – Completar cuestionario (portal del candidato) |
| Orden de mérito | CU028 – Emitir orden de mérito |

## Datos para probar cada flujo

**Preguntas**
- Buscar sin completar ningún criterio → error (Flujo 4.A).
- Modificar o Eliminar sin seleccionar una fila → "Debe seleccionar una pregunta" (Flujos 5.A / 5.B).

**Nueva pregunta** (botón Nuevo de Preguntas)
- Ponderaciones que no suman 10 → la suma se marca en rojo y Aceptar lo rechaza.
- Duplicado por texto: Competencia `GESTION DE PROYECTOS`, Factor `GESTION DEL ALCANCE`, cualquier nombre y el texto
  `LA DESCOMPOSICION DE ESTRUCTURA DE TRABAJO (WBS) FORMA PARTE DE LA DEFINICION DEL ALCANCE?`.

**Evaluar candidatos**
- Agregar sin marcar candidatos → error (Flujo 4.A).
- Agregar a `RODRIGUEZ` (Activo) o `FERNANDEZ` (En Proceso) y presionar Siguiente → error (Flujo 6.A).
- Función `SM-AGIL` → la competencia `LIDERAZGO AGIL` no es evaluable (Flujo 9.A).
- `PEREZ` o `GOMEZ` sobre `DEV-SR` → Finalizar genera las claves de 8 caracteres y permite exportar el Excel.

**Cuestionario** (tipo de documento DNI)

| Documento | Clave | Situación |
|---|---|---|
| 34555666 | ABCD1234 | Activo: instrucciones y armado del cuestionario (4 bloques de 3 preguntas) |
| 38999000 | EFGH5678 | En Proceso: retoma en el bloque 2 y suma un acceso (Flujo 1.C) |
| 40111999 | UVWX1122 | Incompleto: mensaje de datos inválidos |

Si se presiona Siguiente sin responder todo el bloque, aparece el error del Flujo 6.A.

**Orden de mérito**
- Buscar sin criterios → error.
- Empresa `TECHSOLUTIONS S.A.` → `DEV-SR` tiene 6 candidatos y 3 evaluaciones completas.
- `PM-IT` no tiene evaluaciones (Flujo 6.A).
- `DEV-SR` con TODAS → `MARTINEZ` y `LOPEZ` en el orden de mérito, `SOSA` no alcanzó el mínimo y el resto agrupado por estado.
