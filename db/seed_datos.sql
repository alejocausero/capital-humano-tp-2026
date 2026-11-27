-- ============================================================================
-- DATOS INICIALES (SEED): CAPIT@L HUMANO
-- ============================================================================

-- 1. EMPRESAS
INSERT INTO empresa (id_empresa, nombre) VALUES
                                             (1, 'TECHSOLUTIONS S.A.'),
                                             (2, 'BANCO REGIONAL DEL LITORAL');

-- 2. COMPETENCIAS
INSERT INTO competencia (id_competencia, nombre) VALUES
                                                     (1, 'GESTION DE PROYECTOS'),
                                                     (2, 'ARQUITECTURA DE SOFTWARE'),
                                                     (3, 'LEALTAD'),
                                                     (4, 'LIDERAZGO AGIL');

-- 3. FACTORES
INSERT INTO factor (id_factor, nombre, id_competencia) VALUES
                                                           (1, 'GESTION DEL ALCANCE', 1),
                                                           (2, 'GESTION DEL TIEMPO', 1),
                                                           (3, 'PATRONES DE DISENO', 2),
                                                           (4, 'BASES DE DATOS', 2),
                                                           (5, 'CREDIBILIDAD', 3),
                                                           (6, 'COMPROMISO', 3),
                                                           (7, 'FACILITACION DE EQUIPO', 4); -- Solo tendra 1 pregunta para probar Flujo 9.A de CU025

-- 4. PUESTOS Y CARACTERISTICAS
INSERT INTO puesto (codigo, nombre, descripcion, id_empresa, eliminado) VALUES
                                                                            ('DEV-SR', 'DESARROLLADOR FULLSTACK SENIOR', 'DESARROLLO DE APLICACIONES WEB EMPRESARIALES JAVA Y NEXT.JS', 1, FALSE),
                                                                            ('PM-IT', 'LIDER DE PROYECTO TIC', 'GESTION INTEGRAL DE PROYECTOS TECNOLOGICOS Y EQUIPOS AGILES', 2, FALSE),
                                                                            ('SM-AGIL', 'SCRUM MASTER', 'FACILITADOR DE CEREMONIAS AGILES (PUESTO DE PRUEBA INCOMPLETO)', 1, FALSE);

INSERT INTO caracteristica_puesto (codigo, id_competencia, puntaje_requerido) VALUES
                                                                                  ('DEV-SR', 1, 7.00),
                                                                                  ('DEV-SR', 2, 8.00),
                                                                                  ('DEV-SR', 3, 6.50),
                                                                                  ('PM-IT', 1, 8.00),
                                                                                  ('PM-IT', 3, 7.50),
                                                                                  ('SM-AGIL', 3, 7.00),
                                                                                  ('SM-AGIL', 4, 7.50);

-- 5. OPCIONES DE RESPUESTA E ITEMS
INSERT INTO opcion_respuesta (id_opcion, nombre, descripcion) VALUES
                                                                  (1, 'VERDADERO / FALSO', 'OPCION BINARIA DE DOS ALTERNATIVAS'),
                                                                  (2, 'ESCALA LIKERT 5 NIVELES', 'ESCALA GRADUAL DE VALORACION DE 5 NIVELES'),
                                                                  (3, 'MULTIPLE CHOICE 4 OPCIONES', 'SELECCION MULTIPLE DE CUATRO ALTERNATIVAS');

INSERT INTO item_respuesta (id_opcion, orden, descripcion, ponderacion) VALUES
                                                                            (1, 1, 'VERDADERO', 10.00),
                                                                            (1, 2, 'FALSO', 0.00),
                                                                            (2, 1, 'MALO', 0.00),
                                                                            (2, 2, 'REGULAR', 1.00),
                                                                            (2, 3, 'BUENO', 2.00),
                                                                            (2, 4, 'MUY BUENO', 3.00),
                                                                            (2, 5, 'EXCELENTE', 4.00),
                                                                            (3, 1, 'OPCION A', 10.00),
                                                                            (3, 2, 'OPCION B', 0.00),
                                                                            (3, 3, 'OPCION C', 0.00),
                                                                            (3, 4, 'OPCION D', 0.00);

-- 6. PREGUNTAS (Minimo 2 por factor en competencias evaluables; cada pregunta suma 10 puntos)
INSERT INTO pregunta (id_pregunta, nombre, texto_pregunta, descripcion, id_factor, id_opcion) VALUES
-- Factor 1: GESTION DEL ALCANCE
(1, 'WBS DEFINICION ALCANCE', 'LA DESCOMPOSICION DE ESTRUCTURA DE TRABAJO (WBS) FORMA PARTE DE LA DEFINICION DEL ALCANCE?', 'PREGUNTA DE GESTION DE ALCANCE PMI', 1, 1),
(2, 'LINEA BASE REQUERIMIENTOS', 'CUANDO SE DEFINE UN ALCANCE DEBE DEFINIRSE UNA LINEA BASE DE LOS REQUERIMIENTOS?', 'CONTROL DE CAMBIOS DE ALCANCE', 1, 1),
(3, 'VALIDACION DE ENTREGABLES', 'LA VALIDACION DEL ALCANCE CONSISTE EN FORMALIZAR LA ACEPTACION DE LOS ENTREGABLES COMPLETADOS?', 'CIERRE DE ENTREGABLES', 1, 1),
-- Factor 2: GESTION DEL TIEMPO
(4, 'DEPENDENCIA FIN A COMIENZO', 'EN UN CRONOGRAMA, UNA ACTIVIDAD FIN A COMIENZO IMPLICA QUE LA SUCESORA INICIA AL FINALIZAR LA PREDECESORA?', 'DIAGRAMA DE RED', 2, 1),
(5, 'METODOLOGIA VALOR GANADO', 'LA METODOLOGIA DE VALOR GANADO PERMITE PREDECIR EL COSTO FINAL SEGUN LOS AVANCES A LA FECHA?', 'EVM BASICO', 2, 1),
-- Factor 3: PATRONES DE DISENO
(6, 'PATRON SINGLETON', 'EL PATRON SINGLETON GARANTIZA QUE UNA CLASE TENGA UNA UNICA INSTANCIA Y PROVEE UN PUNTO DE ACCESO GLOBAL?', 'PATRONES CREACIONALES GOF', 3, 1),
(7, 'PATRON FACTORY', 'EL PATRON FACTORY DESACOPLA LA INSTANCIACION DE OBJETOS CONCRETOS DE LA LOGICA DE NEGOCIO?', 'PATRONES CREACIONALES GOF', 3, 1),
-- Factor 4: BASES DE DATOS
(8, 'TERCERA FORMA NORMAL', 'UNA TABLA ESTA EN 3FN SI ESTA EN 2FN Y NO TIENE DEPENDENCIAS TRANSITIVAS ENTRE ATRIBUTOS NO CLAVE?', 'NORMALIZACION RELACIONAL', 4, 1),
(9, 'INTEGRIDAD REFERENCIAL', 'UNA CLAVE FORANEA GARANTIZA LA INTEGRIDAD REFERENCIAL ENTRE DOS TABLAS RELACIONADAS?', 'RESTRICCIONES SQL', 4, 1),
-- Factor 5: CREDIBILIDAD
(10, 'NIVEL DE CONFIANZA PROFESIONAL', 'EVALUE SU GRADO DE IDENTIFICACION CON EL CUMPLIMIENTO INTEGRO DE COMPROMISOS LABORALES', 'ESCALA ACTITUDINAL', 5, 2),
(11, 'RESGUARDO DE INFORMACION', 'RESGUARDO SIEMPRE LA INFORMACION CONFIDENCIAL DE LA ORGANIZACION ANTE TERCEROS?', 'ETICA PROFESIONAL', 5, 1),
-- Factor 6: COMPROMISO
(12, 'LOGRO DE OBJETIVOS COLECTIVOS', 'EVALUE SU COMPROMISO CON EL LOGRO DE OBJETIVOS COLECTIVOS DEL EQUIPO DE TRABAJO', 'ESCALA ACTITUDINAL', 6, 2),
(13, 'PROYECTOS ESTRATEGICOS', 'ASUMO RESPONSABILIDAD TOTAL CUANDO SE ME ASIGNAN PROYECTOS ESTRATEGICOS?', 'COMPROMISO ORGANIZACIONAL', 6, 1),
-- Factor 7: FACILITACION DE EQUIPO (Solo 1 pregunta -> incompleta para evaluar)
(14, 'RETROSPECTIVA SCRUM', 'LA RETROSPECTIVA DEL SPRINT TIENE COMO OBJETIVO INSPECCIONAR Y ADAPTAR EL PROCESO DEL EQUIPO?', 'SCRUM GUIDE', 7, 1);

-- Ponderaciones por pregunta (cada pregunta suma exactamente 10 puntos)
INSERT INTO pregunta_item_ponderacion (id_pregunta, id_opcion, orden, ponderacion) VALUES
                                                                                       (1, 1, 1, 10.00), (1, 1, 2, 0.00),
                                                                                       (2, 1, 1, 10.00), (2, 1, 2, 0.00),
                                                                                       (3, 1, 1, 10.00), (3, 1, 2, 0.00),
                                                                                       (4, 1, 1, 10.00), (4, 1, 2, 0.00),
                                                                                       (5, 1, 1, 10.00), (5, 1, 2, 0.00),
                                                                                       (6, 1, 1, 10.00), (6, 1, 2, 0.00),
                                                                                       (7, 1, 1, 10.00), (7, 1, 2, 0.00),
                                                                                       (8, 1, 1, 10.00), (8, 1, 2, 0.00),
                                                                                       (9, 1, 1, 10.00), (9, 1, 2, 0.00),
                                                                                       (10, 2, 1, 0.00), (10, 2, 2, 1.00), (10, 2, 3, 2.00), (10, 2, 4, 3.00), (10, 2, 5, 4.00),
                                                                                       (11, 1, 1, 10.00), (11, 1, 2, 0.00),
                                                                                       (12, 2, 1, 0.00), (12, 2, 2, 1.00), (12, 2, 3, 2.00), (12, 2, 4, 3.00), (12, 2, 5, 4.00),
                                                                                       (13, 1, 1, 10.00), (13, 1, 2, 0.00),
                                                                                       (14, 1, 1, 10.00), (14, 1, 2, 0.00);

-- 7. CANDIDATOS
INSERT INTO candidato (id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email) VALUES
                                                                                                                (1001, 'JUAN', 'PEREZ', 'DNI', '35123456', NULL, 'juan.perez@mail.com'),
                                                                                                                (1002, 'MARIA LAURA', 'GOMEZ', 'DNI', '36789012', NULL, 'maria.gomez@mail.com'),
                                                                                                                (1003, 'CARLOS', 'RODRIGUEZ', 'DNI', '34555666', 'ABCD1234', 'carlos.rodriguez@mail.com'),
                                                                                                                (1004, 'SOFIA', 'FERNANDEZ', 'DNI', '38999000', 'EFGH5678', 'sofia.fernandez@mail.com'),
                                                                                                                (1005, 'LUCAS', 'MARTINEZ', 'DNI', '33111222', 'IJKL9012', 'lucas.martinez@mail.com'),
                                                                                                                (1006, 'VALENTINA', 'LOPEZ', 'DNI', '37444555', 'MNOP3456', 'valentina.lopez@mail.com'),
                                                                                                                (1007, 'DIEGO', 'SOSA', 'DNI', '39222333', 'QRST7890', 'diego.sosa@mail.com'),
                                                                                                                (1008, 'CAMILA', 'RUIZ', 'DNI', '40111999', 'UVWX1122', 'camila.ruiz@mail.com');

-- 8. EVALUACIONES Y CUESTIONARIOS DE PRUEBA (Para CU025, CU026 y CU028)
-- Eval 1: Activa (Candidato 1003 -> para probar Flujo 6.A de CU025 e inicio limpio de CU026)
INSERT INTO evaluacion (id_evaluacion, fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa) VALUES
                                                                                                                (1, NULL, 'Activo', 1003, 'DEV-SR', 1),
                                                                                                                (2, NULL, 'En Proceso', 1004, 'DEV-SR', 1),
                                                                                                                (3, '2026-11-10 11:30:00', 'Completo', 1005, 'DEV-SR', 1),
                                                                                                                (4, '2026-11-11 15:20:00', 'Completo', 1006, 'DEV-SR', 1),
                                                                                                                (5, '2026-11-12 10:15:00', 'Completo', 1007, 'DEV-SR', 1),
                                                                                                                (6, NULL, 'Incompleto', 1008, 'DEV-SR', 1);

INSERT INTO cuestionario (id_cuestionario, id_evaluacion, instrucciones, tiempo_limite, estado, clave_ingreso, fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos) VALUES
                                                                                                                                                                                              (1, 1, 'Lea atentamente cada pregunta antes de responder.', 45, 'Activo', 'ABCD1234', CURRENT_TIMESTAMP, NULL, NULL, NULL, 0),
                                                                                                                                                                                              (2, 2, 'Lea atentamente cada pregunta antes de responder.', 45, 'En Proceso', 'EFGH5678', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP - INTERVAL '10 minutes', NULL, CURRENT_TIMESTAMP - INTERVAL '5 minutes', 1),
                                                                                                                                                                                              (3, 3, 'Lea atentamente cada pregunta antes de responder.', 45, 'Completo', 'IJKL9012', '2026-11-10 10:50:00', '2026-11-10 10:55:00', '2026-11-10 11:30:00', '2026-11-10 11:30:00', 1),
                                                                                                                                                                                              (4, 4, 'Lea atentamente cada pregunta antes de responder.', 45, 'Completo', 'MNOP3456', '2026-11-11 14:40:00', '2026-11-11 14:45:00', '2026-11-11 15:20:00', '2026-11-11 15:20:00', 1),
                                                                                                                                                                                              (5, 5, 'Lea atentamente cada pregunta antes de responder.', 45, 'Completo', 'QRST7890', '2026-11-12 09:30:00', '2026-11-12 09:35:00', '2026-11-12 10:15:00', '2026-11-12 10:15:00', 1),
                                                                                                                                                                                              (6, 6, 'Lea atentamente cada pregunta antes de responder.', 45, 'Incompleto', 'UVWX1122', '2026-11-13 09:00:00', '2026-11-13 09:05:00', NULL, '2026-11-13 09:32:00', 2);

-- Fecha del ultimo cambio de estado de cada cuestionario. El 6 paso a Incompleto al vencer el tiempo (09:05 + 45 min),
-- despues de su ultimo ingreso (09:32).
UPDATE cuestionario SET fecha_cambio_estado = COALESCE(fecha_fin, fecha_inicio, fecha_creacion);
UPDATE cuestionario SET fecha_cambio_estado = '2026-11-13 09:51:00' WHERE id_cuestionario = 6;

-- Preguntas precargadas del Cuestionario 2 (En Proceso - Bloque 1 respondido, Bloque 2 pendiente)
-- Se copian el texto, la opcion de respuesta y sus ponderaciones, igual que al armar un cuestionario desde la aplicacion.
INSERT INTO cuestionario_pregunta (id_cuestionario, id_pregunta, orden_pregunta, bloque, texto_pregunta, id_opcion)
SELECT 2, p.id_pregunta, v.orden, v.bloque, p.texto_pregunta, p.id_opcion
FROM (VALUES (1, 1, 1), (4, 2, 1), (6, 3, 1), (8, 4, 2), (11, 5, 2), (13, 6, 2)) AS v(id_pregunta, orden, bloque)
         JOIN pregunta p ON p.id_pregunta = v.id_pregunta;

INSERT INTO cuestionario_pregunta_item (id_cuestionario, id_pregunta, orden, descripcion, ponderacion)
SELECT cp.id_cuestionario, cp.id_pregunta, ir.orden, ir.descripcion, COALESCE(pip.ponderacion, ir.ponderacion)
FROM cuestionario_pregunta cp
         JOIN item_respuesta ir ON ir.id_opcion = cp.id_opcion
         LEFT JOIN pregunta_item_ponderacion pip
                   ON pip.id_pregunta = cp.id_pregunta AND pip.id_opcion = ir.id_opcion AND pip.orden = ir.orden
WHERE cp.id_cuestionario = 2;

INSERT INTO respuesta_completada (id_cuestionario, id_pregunta, id_opcion, orden_item) VALUES
                                                                                           (2, 1, 1, 1), (2, 4, 1, 1), (2, 6, 1, 1);

-- Resultados precargados para Orden de Merito (CU028)
INSERT INTO resultado_evaluacion (id_resultado, id_evaluacion, puntaje_total, aprobado) VALUES
                                                                                            (3, 3, 8.83, TRUE),
                                                                                            (4, 4, 8.17, TRUE),
                                                                                            (5, 5, 6.83, FALSE);

INSERT INTO resultado_competencia (id_resultado, id_competencia, puntaje_requerido, puntaje_obtenido, diferencia, estado) VALUES
                                                                                                                              (3, 1, 7.00, 9.00, 2.00, 'APROBADO'),
                                                                                                                              (3, 2, 8.00, 9.50, 1.50, 'APROBADO'),
                                                                                                                              (3, 3, 6.50, 8.00, 1.50, 'APROBADO'),
                                                                                                                              (4, 1, 7.00, 8.50, 1.50, 'APROBADO'),
                                                                                                                              (4, 2, 8.00, 8.50, 0.50, 'APROBADO'),
                                                                                                                              (4, 3, 6.50, 7.50, 1.00, 'APROBADO'),
                                                                                                                              (5, 1, 7.00, 8.00, 1.00, 'APROBADO'),
                                                                                                                              (5, 2, 8.00, 5.00, -3.00, 'NO ALCANZO'),
                                                                                                                              (5, 3, 6.50, 7.50, 1.00, 'APROBADO');

-- Sincronizacion de secuencias IDENTITY
SELECT setval(pg_get_serial_sequence('empresa', 'id_empresa'), COALESCE((SELECT MAX(id_empresa) FROM empresa), 1));
SELECT setval(pg_get_serial_sequence('competencia', 'id_competencia'), COALESCE((SELECT MAX(id_competencia) FROM competencia), 1));
SELECT setval(pg_get_serial_sequence('factor', 'id_factor'), COALESCE((SELECT MAX(id_factor) FROM factor), 1));
SELECT setval(pg_get_serial_sequence('opcion_respuesta', 'id_opcion'), COALESCE((SELECT MAX(id_opcion) FROM opcion_respuesta), 1));
SELECT setval(pg_get_serial_sequence('pregunta', 'id_pregunta'), COALESCE((SELECT MAX(id_pregunta) FROM pregunta), 1));
SELECT setval(pg_get_serial_sequence('candidato', 'id_candidato'), COALESCE((SELECT MAX(id_candidato) FROM candidato), 1));
SELECT setval(pg_get_serial_sequence('evaluacion', 'id_evaluacion'), COALESCE((SELECT MAX(id_evaluacion) FROM evaluacion), 1));
SELECT setval(pg_get_serial_sequence('cuestionario', 'id_cuestionario'), COALESCE((SELECT MAX(id_cuestionario) FROM cuestionario), 1));
SELECT setval(pg_get_serial_sequence('resultado_evaluacion', 'id_resultado'), COALESCE((SELECT MAX(id_resultado) FROM resultado_evaluacion), 1));