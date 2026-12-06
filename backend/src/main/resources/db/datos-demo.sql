-- =====================================================================
-- ChibchaWeb — datos de demostración para la sustentación
-- =====================================================================
-- Se ejecuta DESPUÉS de schema.sql, sobre una base recién creada:
--   \i C:/ruta/al/repo/chibchaWeb/backend/src/main/resources/db/datos-demo.sql
--
-- Todas las cuentas tienen la contraseña  Chibcha2026
-- (el administrador NO está aquí: lo crea el backend al arrancar, con ADMIN_PASSWORD).
--
-- Las fechas son relativas al día en que se carga el script (pagos del mes
-- pasado para las comisiones, tickets de los últimos días, etc.), así que
-- los datos se ven coherentes en cualquier fecha. Las tarjetas se guardan
-- cifradas con el mismo algoritmo del sistema (Strategy, según el último dígito).
-- Generado con las clases del backend; no editar a mano los números cifrados.
-- =====================================================================

BEGIN;

-- Cuentas de usuario (contraseña: Chibcha2026)
INSERT INTO usuario (id_usuario, correo, nombre_mostrado, contrasena_hash, rol, estado, fecha_creacion, ultimo_acceso, fecha_cambio_contrasena) VALUES
  (2, 'laura.mendez@chibchaweb.co', 'Laura Méndez', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'GESTOR_PERFILES', 'ACTIVO', (CURRENT_DATE + -400 + TIME '08:30'), (CURRENT_DATE + -1 + TIME '09:15'), (CURRENT_DATE + -400 + TIME '08:30')),
  (3, 'andres.gomez@chibchaweb.co', 'Andrés Gómez', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -380 + TIME '08:30'), (CURRENT_DATE + 0 + TIME '09:15'), (CURRENT_DATE + -380 + TIME '08:30')),
  (4, 'paola.rincon@chibchaweb.co', 'Paola Rincón', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -200 + TIME '08:30'), (CURRENT_DATE + -4 + TIME '09:15'), (CURRENT_DATE + -200 + TIME '08:30')),
  (5, 'sofia.castro@chibchaweb.co', 'Sofía Castro', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'SOPORTE_TECNICO', 'ACTIVO', (CURRENT_DATE + -360 + TIME '08:30'), (CURRENT_DATE + -1 + TIME '09:15'), (CURRENT_DATE + -360 + TIME '08:30')),
  (6, 'ana.torres@chibchaweb.co', 'Ana Torres', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'SOPORTE_TECNICO', 'ACTIVO', (CURRENT_DATE + -300 + TIME '08:30'), (CURRENT_DATE + -2 + TIME '09:15'), (CURRENT_DATE + -300 + TIME '08:30')),
  (7, 'julian.pardo@chibchaweb.co', 'Julián Pardo', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'SOPORTE_TECNICO', 'ACTIVO', (CURRENT_DATE + -500 + TIME '08:30'), (CURRENT_DATE + 0 + TIME '09:15'), (CURRENT_DATE + -500 + TIME '08:30')),
  (8, 'ricardo.salazar@chibchaweb.co', 'Ricardo Salazar', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'SOPORTE_TECNICO', 'ACTIVO', (CURRENT_DATE + -650 + TIME '08:30'), (CURRENT_DATE + -3 + TIME '09:15'), (CURRENT_DATE + -650 + TIME '08:30')),
  (9, 'mateo.vargas@chibchaweb.co', 'Mateo Vargas', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'SOPORTE_TECNICO', 'ACTIVO', (CURRENT_DATE + -2 + TIME '08:30'), NULL, (CURRENT_DATE + -2 + TIME '08:30')),
  (10, 'camila.herrera@correo.com', 'Camila Herrera', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -540 + TIME '08:30'), (CURRENT_DATE + 0 + TIME '09:15'), (CURRENT_DATE + -540 + TIME '08:30')),
  (11, 'maria.ruiz@correo.com', 'María Fernanda Ruiz', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -300 + TIME '08:30'), (CURRENT_DATE + -2 + TIME '09:15'), (CURRENT_DATE + -300 + TIME '08:30')),
  (12, 'daniel.ruiz@correo.com', 'Daniel Ruiz', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -420 + TIME '08:30'), (CURRENT_DATE + -5 + TIME '09:15'), (CURRENT_DATE + -420 + TIME '08:30')),
  (13, 'jorge.diaz@correo.com', 'Jorge Díaz', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -250 + TIME '08:30'), (CURRENT_DATE + -6 + TIME '09:15'), (CURRENT_DATE + -250 + TIME '08:30')),
  (14, 'laura.pineda@correo.com', 'Laura Pineda', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -90 + TIME '08:30'), (CURRENT_DATE + -1 + TIME '09:15'), (CURRENT_DATE + -90 + TIME '08:30')),
  (15, 'valentina.ortiz@correo.com', 'Valentina Ortiz', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -1 + TIME '08:30'), NULL, (CURRENT_DATE + -1 + TIME '08:30')),
  (16, 'felipe.rojas@correo.com', 'Felipe Rojas', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'CLIENTE', 'SUSPENDIDO', (CURRENT_DATE + -700 + TIME '08:30'), (CURRENT_DATE + -60 + TIME '09:15'), (CURRENT_DATE + -700 + TIME '08:30')),
  (17, 'pagos@distnorte.co', 'Distribuciones del Norte', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -800 + TIME '08:30'), (CURRENT_DATE + -3 + TIME '09:15'), (CURRENT_DATE + -800 + TIME '08:30')),
  (18, 'admin@webpartners.co', 'WebPartners Colombia', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -600 + TIME '08:30'), (CURRENT_DATE + -7 + TIME '09:15'), (CURRENT_DATE + -600 + TIME '08:30')),
  (19, 'contacto@redesandinas.co', 'Redes Andinas', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -330 + TIME '08:30'), (CURRENT_DATE + 0 + TIME '09:15'), (CURRENT_DATE + -330 + TIME '08:30')),
  (20, 'gerencia@hostingpro.co', 'HostingPro', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -150 + TIME '08:30'), (CURRENT_DATE + -10 + TIME '09:15'), (CURRENT_DATE + -150 + TIME '08:30')),
  (21, 'contacto@conectadigital.co', 'Conecta Digital', '$2a$10$BSpKWp5UyXsftA6ylC0IQuYpwMxw5sqREzOjPRFT.WfMJUklc8Aha', 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -1 + TIME '08:30'), NULL, (CURRENT_DATE + -1 + TIME '08:30'));

-- Perfiles de negocio (los de Mateo Vargas, Valentina Ortiz y Conecta Digital quedan por completar)
INSERT INTO perfil (id_perfil, id_usuario, tipo_perfil, estado, fecha_creacion, nombres, apellidos, tipo_documento, numero_documento, telefono, correo_contacto, pais, departamento, ciudad, codigo_postal, linea_direccion) VALUES
  (2, 2, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -400 + TIME '09:00'), 'Laura', 'Méndez Arango', 'CC', '52345678', '+57 310 222 3344', 'laura.mendez@chibchaweb.co', 'Colombia', 'Cundinamarca', 'Bogotá', '110111', 'Calle 93 # 11-20'),
  (3, 3, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -380 + TIME '09:00'), 'Andrés', 'Gómez Pérez', 'CC', '1018456789', '+57 312 456 7788', 'andres.gomez@chibchaweb.co', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Carrera 15 # 85-30'),
  (4, 4, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -200 + TIME '09:00'), 'Paola', 'Rincón Silva', 'CC', '1032456123', '+57 315 987 6543', 'paola.rincon@chibchaweb.co', 'Colombia', 'Antioquia', 'Medellín', NULL, 'Calle 10 # 43-12'),
  (5, 5, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -360 + TIME '09:00'), 'Sofía', 'Castro León', 'CC', '1019884345', '+57 320 418 7766', 'sofia.castro@chibchaweb.co', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Carrera 7 # 45-12'),
  (6, 6, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -300 + TIME '09:00'), 'Ana', 'Torres Díaz', 'CC', '52987456', '+57 301 555 1122', 'ana.torres@chibchaweb.co', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Calle 53 # 24-10'),
  (7, 7, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -500 + TIME '09:00'), 'Julián', 'Pardo Mesa', 'CC', '80123654', '+57 300 781 2245', 'julian.pardo@chibchaweb.co', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Av. Suba # 115-60'),
  (8, 8, 'EMPLEADO', 'ACTIVO', (CURRENT_DATE + -650 + TIME '09:00'), 'Ricardo', 'Salazar Ruiz', 'CC', '79456123', '+57 318 640 2210', 'ricardo.salazar@chibchaweb.co', 'Colombia', 'Valle del Cauca', 'Cali', NULL, 'Calle 5 # 38-25'),
  (9, 9, 'EMPLEADO', 'PENDIENTE_COMPLETAR', (CURRENT_DATE + -2 + TIME '09:00'), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
  (10, 10, 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -540 + TIME '09:00'), 'Camila', 'Herrera Ríos', 'CC', '1020456789', '+57 310 555 0142', 'camila.herrera@correo.com', 'Colombia', 'Cundinamarca', 'Bogotá', '110231', 'Calle 72 # 10-34, Apto 501'),
  (11, 11, 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -300 + TIME '09:00'), 'María Fernanda', 'Ruiz', 'CC', '1098765432', '+57 315 678 9012', 'maria.ruiz@correo.com', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Cra 15 # 88-40'),
  (12, 12, 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -420 + TIME '09:00'), 'Daniel', 'Ruiz Cabrera', 'CC', '1130456781', '+57 311 234 5566', 'daniel.ruiz@correo.com', 'Colombia', 'Antioquia', 'Medellín', NULL, 'Calle 33 # 74-15'),
  (13, 13, 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -250 + TIME '09:00'), 'Jorge', 'Díaz Molina', 'CE', '456789', '+57 317 890 1234', 'jorge.diaz@correo.com', 'Colombia', 'Atlántico', 'Barranquilla', NULL, 'Carrera 53 # 76-110'),
  (14, 14, 'CLIENTE', 'ACTIVO', (CURRENT_DATE + -90 + TIME '09:00'), 'Laura', 'Pineda Rojas', 'CC', '1015678901', '+57 304 321 9876', 'laura.pineda@correo.com', 'Colombia', 'Santander', 'Bucaramanga', NULL, 'Calle 45 # 27-18'),
  (15, 15, 'CLIENTE', 'PENDIENTE_COMPLETAR', (CURRENT_DATE + -1 + TIME '09:00'), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
  (16, 16, 'CLIENTE', 'INACTIVO', (CURRENT_DATE + -700 + TIME '09:00'), 'Felipe', 'Rojas Quintero', 'CC', '79654123', '+57 313 456 1020', 'felipe.rojas@correo.com', 'Colombia', 'Risaralda', 'Pereira', NULL, 'Carrera 8 # 20-45'),
  (17, 17, 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -800 + TIME '09:00'), NULL, NULL, 'NIT', '900.876.543-2', '+57 605 368 2210', 'pagos@distnorte.co', 'Colombia', 'Atlántico', 'Barranquilla', NULL, 'Cra 54 # 72-80'),
  (18, 18, 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -600 + TIME '09:00'), NULL, NULL, 'NIT', '901.112.334-5', '+57 601 745 3300', 'admin@webpartners.co', 'Colombia', 'Cundinamarca', 'Bogotá', NULL, 'Calle 100 # 8A-55, Of. 702'),
  (19, 19, 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -330 + TIME '09:00'), NULL, NULL, 'NIT', '901.234.567-8', '+57 607 643 1122', 'contacto@redesandinas.co', 'Colombia', 'Santander', 'Bucaramanga', NULL, 'Carrera 27 # 36-14'),
  (20, 20, 'DISTRIBUIDOR', 'ACTIVO', (CURRENT_DATE + -150 + TIME '09:00'), NULL, NULL, 'NIT', '900.455.887-1', '+57 604 444 5566', 'gerencia@hostingpro.co', 'Colombia', 'Antioquia', 'Medellín', NULL, 'Calle 10 Sur # 50-28'),
  (21, 21, 'DISTRIBUIDOR', 'PENDIENTE_COMPLETAR', (CURRENT_DATE + -1 + TIME '09:00'), NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);

INSERT INTO perfil_empleado (id_perfil, cargo, nivel_soporte, fecha_ingreso) VALUES
  (2, 'Gestora de perfiles', NULL, CURRENT_DATE + -400),
  (3, 'Analista de dominios', NULL, CURRENT_DATE + -380),
  (4, 'Analista de comisiones', NULL, CURRENT_DATE + -200),
  (5, 'Técnica de soporte', 'NIVEL1', CURRENT_DATE + -360),
  (6, 'Analista de soporte', 'NIVEL1', CURRENT_DATE + -300),
  (7, 'Ingeniero de soporte', 'NIVEL2', CURRENT_DATE + -500),
  (8, 'Especialista en infraestructura', 'NIVEL3', CURRENT_DATE + -650),
  (9, NULL, NULL, NULL);

INSERT INTO perfil_cliente (id_perfil, id_plan, periodicidad, fecha_proximo_vencimiento) VALUES
  (10, (SELECT id_plan FROM plan_hosting WHERE nombre = 'ORO'), 'TRIMESTRAL', (CURRENT_DATE + 10 + TIME '00:00')),
  (11, (SELECT id_plan FROM plan_hosting WHERE nombre = 'PLATA'), 'MENSUAL', (CURRENT_DATE + 45 + TIME '00:00')),
  (12, (SELECT id_plan FROM plan_hosting WHERE nombre = 'PLATINO'), 'ANUAL', (CURRENT_DATE + 200 + TIME '00:00')),
  (13, (SELECT id_plan FROM plan_hosting WHERE nombre = 'ORO'), 'SEMESTRAL', (CURRENT_DATE + 60 + TIME '00:00')),
  (14, (SELECT id_plan FROM plan_hosting WHERE nombre = 'PLATA'), 'MENSUAL', (CURRENT_DATE + 5 + TIME '00:00')),
  (15, NULL, NULL, NULL),
  (16, (SELECT id_plan FROM plan_hosting WHERE nombre = 'PLATA'), 'MENSUAL', (CURRENT_DATE + -40 + TIME '00:00'));

INSERT INTO perfil_distribuidor (id_perfil, razon_social, representante_legal, categoria, fecha_categoria, total_dominios, dominios_pendientes_facturar) VALUES
  (17, 'Distribuciones del Norte S.A.S.', 'Héctor Barrios Lozano', 'PREMIUM', CURRENT_DATE + -230, 214, 6),
  (18, 'WebPartners Colombia S.A.S.', 'Natalia Cárdenas Gil', 'PREMIUM', CURRENT_DATE + -120, 160, 0),
  (19, 'Redes Andinas S.A.S.', 'Germán Ospina Ruiz', 'BASICO', CURRENT_DATE + -330, 88, 12),
  (20, 'HostingPro Ltda.', 'Diana Cifuentes Mora', 'BASICO', CURRENT_DATE + -150, 40, 0),
  (21, NULL, NULL, 'BASICO', NULL, 0, 0);

INSERT INTO sitio_web (id_sitio, id_perfil_cliente, nombre_dominio, plataforma, estado) VALUES
  (1, 10, 'tiendacamila.com', 'UNIX', 'ACTIVO'),
  (2, 11, 'mariaruiz.net', 'UNIX', 'ACTIVO'),
  (3, 12, 'drcabrera.com', 'WINDOWS', 'ACTIVO'),
  (4, 12, 'danielruizfotografia.com', 'UNIX', 'ACTIVO'),
  (5, 13, 'diazmolina.co', 'UNIX', 'ACTIVO'),
  (6, 14, 'lauraspa.com.co', 'WINDOWS', 'ACTIVO'),
  (7, 16, 'rojasquintero.com', 'UNIX', 'INACTIVO');

-- Tarjetas asociadas. Laura Pineda tiene una terminada en 9999: la entidad simulada rechaza sus cobros.
INSERT INTO medio_pago (id_medio_pago, tipo_medio, id_perfil, titular, activo, franquicia, numero_cifrado, ultimos_digitos, algoritmo_cifrado, fecha_expiracion, verificada) VALUES
  (1, 'TARJETA_CREDITO', 10, 'CAMILA HERRERA RIOS', TRUE, 'VISA', '775f5854505b51655d5a725a5d56525f', '4417', 'XOR', DATE '2028-08-01', TRUE),
  (2, 'TARJETA_CREDITO', 11, 'MARIA FERNANDA RUIZ', TRUE, 'MASTERCARD', '8833333333333337', '0004', 'CESAR', DATE '2029-11-01', TRUE),
  (3, 'TARJETA_CREDITO', 12, 'DANIEL RUIZ CABRERA', TRUE, 'DINERS', '63892632358237', '5904', 'CESAR', DATE '2028-05-01', TRUE),
  (4, 'TARJETA_CREDITO', 13, 'JORGE DIAZ MOLINA', TRUE, 'VISA', '775d5a5b525c596f5551775b5f56555f', '6467', 'XOR', DATE '2029-02-01', TRUE),
  (5, 'TARJETA_CREDITO', 14, 'LAURA PINEDA ROJAS', TRUE, 'VISA', '9999246518336194', '9999', 'INVERSO', DATE '2028-09-01', TRUE),
  (6, 'TARJETA_CREDITO', 16, 'FELIPE ROJAS QUINTERO', TRUE, 'VISA', '77585b56535856665c5a745e5c56505b', '5433', 'XOR', DATE '2027-04-01', TRUE),
  (7, 'TARJETA_CREDITO', 17, 'DISTRIBUCIONES DEL NORTE SAS', TRUE, 'MASTERCARD', '765c5b57515b526356527258505b535b', '9903', 'XOR', DATE '2028-12-01', TRUE),
  (8, 'TARJETA_CREDITO', 18, 'WEBPARTNERS COLOMBIA SAS', TRUE, 'VISA', '7718508211550041', '7718', 'CESAR', DATE '2029-06-01', TRUE),
  (9, 'TARJETA_CREDITO', 19, 'REDES ANDINAS SAS', TRUE, 'MASTERCARD', '8438438438431163', '8830', 'CESAR', DATE '2029-03-01', TRUE),
  (10, 'TARJETA_CREDITO', 20, 'HOSTINGPRO LTDA', TRUE, 'VISA', '7357330486015523', '2290', 'CESAR', DATE '2028-07-01', TRUE);

-- Pagos de hosting (clientes) y de dominios (distribuidores)
INSERT INTO pago (id_pago, tipo_pago, id_medio_pago, monto, moneda, fecha, estado, codigo_autorizacion, motivo_rechazo, franquicia, ultimos_digitos, id_perfil_cliente, id_perfil_distribuidor, cantidad_dominios) VALUES
  (1, 'HOSTING', 1, 240000, 'COP', (CURRENT_DATE + -170 + TIME '19:05'), 'APROBADO', 'V-107313', NULL, 'VISA', '4417', 10, NULL, NULL),
  (2, 'HOSTING', 1, 240000, 'COP', (CURRENT_DATE + -80 + TIME '11:42'), 'APROBADO', 'V-114626', NULL, 'VISA', '4417', 10, NULL, NULL),
  (3, 'HOSTING', 2, 40000, 'COP', (CURRENT_DATE + -15 + TIME '08:20'), 'APROBADO', 'M-121939', NULL, 'MASTERCARD', '0004', 11, NULL, NULL),
  (4, 'HOSTING', 3, 1800000, 'COP', (CURRENT_DATE + -165 + TIME '16:10'), 'APROBADO', 'D-129252', NULL, 'DINERS', '5904', 12, NULL, NULL),
  (5, 'HOSTING', 4, 480000, 'COP', (CURRENT_DATE + -120 + TIME '10:00'), 'APROBADO', 'V-136565', NULL, 'VISA', '6467', 13, NULL, NULL),
  (6, 'HOSTING', 5, 40000, 'COP', (CURRENT_DATE + -25 + TIME '18:30'), 'APROBADO', 'V-143878', NULL, 'VISA', '9999', 14, NULL, NULL),
  (7, 'HOSTING', 5, 40000, 'COP', (CURRENT_DATE + -1 + TIME '12:05'), 'FALLIDO', NULL, 'Fondos insuficientes', 'VISA', '9999', 14, NULL, NULL),
  (8, 'DOMINIOS', 7, 700000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-2 month' + INTERVAL '11 day' + TIME '15:00'), 'APROBADO', 'M-158504', NULL, 'MASTERCARD', '9903', NULL, 17, 20),
  (9, 'DOMINIOS', 8, 525000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-2 month' + INTERVAL '17 day' + TIME '11:30'), 'APROBADO', 'V-165817', NULL, 'VISA', '7718', NULL, 18, 15),
  (10, 'DOMINIOS', 7, 1050000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '9 day' + TIME '09:40'), 'APROBADO', 'M-173130', NULL, 'MASTERCARD', '9903', NULL, 17, 30),
  (11, 'DOMINIOS', 8, 700000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '13 day' + TIME '14:15'), 'APROBADO', 'V-180443', NULL, 'VISA', '7718', NULL, 18, 20),
  (12, 'DOMINIOS', 9, 280000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '7 day' + TIME '10:05'), 'APROBADO', 'M-187756', NULL, 'MASTERCARD', '8830', NULL, 19, 8),
  (13, 'DOMINIOS', 9, 140000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '21 day' + TIME '17:50'), 'APROBADO', 'M-195069', NULL, 'MASTERCARD', '8830', NULL, 19, 4),
  (14, 'DOMINIOS', 10, 280000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '18 day' + TIME '12:00'), 'APROBADO', 'V-202382', NULL, 'VISA', '2290', NULL, 20, 8),
  (15, 'DOMINIOS', 10, 280000, 'COP', (date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '24 day' + TIME '12:30'), 'FALLIDO', NULL, 'Tarjeta rechazada por la entidad', 'VISA', '2290', NULL, 20, 8);

-- Comisiones de hace dos meses, ya pagadas (los cheques nuevos siguen desde el folio 0141)
INSERT INTO comision (id_comision, id_perfil_distribuidor, periodo_inicio, periodo_fin, monto_base, porcentaje, monto_comision, estado) VALUES
  (1, 17, (date_trunc('month', CURRENT_DATE) - INTERVAL '2 month')::date, (date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' - INTERVAL '1 day')::date, 700000, 15.00, 105000, 'PAGADA'),
  (2, 18, (date_trunc('month', CURRENT_DATE) - INTERVAL '2 month')::date, (date_trunc('month', CURRENT_DATE) - INTERVAL '1 month' - INTERVAL '1 day')::date, 525000, 15.00, 78750, 'PAGADA');

INSERT INTO cheque (id_cheque, id_comision, id_empleado_emisor, folio, monto, nombre_beneficiario, fecha_emision) VALUES
  (1, 1, 4, 'CHQ-' || to_char(((date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '1 day' + TIME '10:00'))::date, 'YYYY') || '-0139', 105000, 'Distribuciones del Norte S.A.S.', ((date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '1 day' + TIME '10:00'))::date),
  (2, 2, 4, 'CHQ-' || to_char(((date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '1 day' + TIME '10:00'))::date, 'YYYY') || '-0140', 78750, 'WebPartners Colombia S.A.S.', ((date_trunc('month', CURRENT_DATE) + INTERVAL '-1 month' + INTERVAL '1 day' + TIME '10:00'))::date);

-- Solicitudes de dominio: 3 pendientes, 2 enviadas al registrador y 1 rechazada
INSERT INTO solicitud_dominio (id_solicitud, tipo_tramite, id_solicitante, id_empleado_atiende, estado, fecha_solicitud, fecha_atencion, fecha_envio, motivo_rechazo, xml_generado, nombre_dominio, codigo_autorizacion) VALUES
  (1170, 'REGISTRO', 13, 3, 'ENVIADA', (CURRENT_DATE + -20 + TIME '09:10'), (CURRENT_DATE + -19 + TIME '15:25'), (CURRENT_DATE + -19 + TIME '15:25'), NULL, '<?xml version="1.0" encoding="UTF-8"?>
<solicitudDominio id="SD-1170" tipo="REGISTRO">
  <dominio>jorgediazmolina.com</dominio>
  <titular>
    <nombre>Jorge Díaz Molina</nombre>
    <correo>jorge.diaz@correo.com</correo>
  </titular>
  <fechaEnvio>' || to_char((CURRENT_DATE + -19 + TIME '15:25'), 'YYYY-MM-DD"T"HH24:MI:SS') || '</fechaEnvio>
</solicitudDominio>
', NULL, NULL),
  (1176, 'TRANSFERENCIA', 12, 3, 'ENVIADA', (CURRENT_DATE + -15 + TIME '11:00'), (CURRENT_DATE + -2 + TIME '10:40'), (CURRENT_DATE + -2 + TIME '10:40'), NULL, '<?xml version="1.0" encoding="UTF-8"?>
<solicitudDominio id="SD-1176" tipo="TRANSFERENCIA">
  <dominio>drcabrera.com</dominio>
  <titular>
    <nombre>Daniel Ruiz Cabrera</nombre>
    <correo>daniel.ruiz@correo.com</correo>
  </titular>
  <codigoAutorizacion>Zt8#qL2mW9x</codigoAutorizacion>
  <fechaEnvio>' || to_char((CURRENT_DATE + -2 + TIME '10:40'), 'YYYY-MM-DD"T"HH24:MI:SS') || '</fechaEnvio>
</solicitudDominio>
', 'drcabrera.com', 'Zt8#qL2mW9x'),
  (1179, 'REGISTRO', 14, 4, 'RECHAZADA', (CURRENT_DATE + -12 + TIME '16:45'), (CURRENT_DATE + -11 + TIME '09:30'), NULL, 'Ninguna de las dos opciones solicitadas está disponible.', NULL, NULL, NULL),
  (1182, 'REGISTRO', 12, NULL, 'PENDIENTE', (CURRENT_DATE + -3 + TIME '14:05'), NULL, NULL, NULL, NULL, NULL, NULL),
  (1185, 'TRANSFERENCIA', 11, NULL, 'PENDIENTE', (CURRENT_DATE + -2 + TIME '09:00'), NULL, NULL, NULL, NULL, 'mariaruiz.net', '9Kx#p2Rt7Lm'),
  (1187, 'REGISTRO', 10, NULL, 'PENDIENTE', (CURRENT_DATE + -1 + TIME '10:42'), NULL, NULL, NULL, NULL, NULL, NULL);

INSERT INTO opcion_dominio (id_opcion, id_solicitud, nombre_dominio, prioridad, estado_verificacion, seleccionada) VALUES
  (1, 1170, 'jorgediaz.com', 1, 'NO_DISPONIBLE', FALSE),
  (2, 1170, 'jorgediazmolina.com', 2, 'DISPONIBLE', TRUE),
  (3, 1179, 'laurapineda.com', 1, 'NO_DISPONIBLE', FALSE),
  (4, 1179, 'lpineda.co', 2, 'NO_DISPONIBLE', FALSE),
  (5, 1182, 'danielruiz.com', 1, 'PENDIENTE', FALSE),
  (6, 1182, 'druiz.co', 2, 'PENDIENTE', FALSE),
  (7, 1182, 'danielruiz.net', 3, 'PENDIENTE', FALSE),
  (8, 1187, 'tiendacamila.co', 1, 'PENDIENTE', FALSE),
  (9, 1187, 'camilaherrera.com', 2, 'PENDIENTE', FALSE);

INSERT INTO dominio_tramitado (id_dominio, id_solicitud, nombre_dominio, tipo_tramite, fecha_tramite) VALUES
  (1, 1170, 'jorgediazmolina.com', 'REGISTRO', ((CURRENT_DATE + -19 + TIME '15:25'))::date),
  (2, 1176, 'drcabrera.com', 'TRANSFERENCIA', ((CURRENT_DATE + -2 + TIME '10:40'))::date);

-- Tickets de soporte en los tres niveles
INSERT INTO ticket (id_ticket, id_perfil_cliente, id_sitio, asunto, descripcion, estado, nivel_actual, fecha_creacion, fecha_cierre) VALUES
  (254, 10, 1, 'Lentitud en el panel de hosting', 'El panel de hosting tarda más de un minuto en cargar desde el lunes.', 'RESUELTO', 'NIVEL1', (CURRENT_DATE + -75 + TIME '09:30'), (CURRENT_DATE + -74 + TIME '11:10')),
  (291, 10, 1, 'Certificado SSL vencido', 'El navegador muestra que la conexión no es segura al entrar a tiendacamila.com.', 'RESUELTO', 'NIVEL1', (CURRENT_DATE + -6 + TIME '10:00'), (CURRENT_DATE + -5 + TIME '15:20')),
  (309, 13, 5, 'Caída intermitente del sitio', 'El sitio diazmolina.co deja de responder varias veces al día durante unos minutos.', 'ESCALADO', 'NIVEL3', (CURRENT_DATE + -10 + TIME '08:45'), NULL),
  (315, 12, 3, 'La base de datos del sitio no responde', 'Mi página muestra «Error estableciendo conexión con la base de datos» desde el martes. Ya intenté reiniciar el servicio desde el panel de hosting.', 'ESCALADO', 'NIVEL2', (CURRENT_DATE + -8 + TIME '10:05'), NULL),
  (318, 10, 1, 'El sitio muestra error 500', 'Desde ayer en la tarde, al entrar a tiendacamila.com aparece «Error 500 – Internal Server Error». No he hecho cambios en el sitio y mis clientes no pueden comprar.', 'ESCALADO', 'NIVEL2', (CURRENT_DATE + -4 + TIME '18:40'), NULL),
  (320, 14, 6, 'Error al subir archivos por FTP', 'El cliente FTP se desconecta cuando intento subir archivos de más de 10 MB.', 'PENDIENTE', 'NIVEL1', (CURRENT_DATE + -2 + TIME '16:20'), NULL),
  (322, 11, 2, 'Correo corporativo no envía mensajes', 'Desde esta mañana los correos que envío desde contacto@mariaruiz.net quedan en la bandeja de salida y no llegan a los destinatarios.', 'PENDIENTE', 'NIVEL1', (CURRENT_DATE + -1 + TIME '08:15'), NULL),
  (324, 13, 5, 'No puedo acceder al panel de control', 'Al iniciar sesión en el panel de control del hosting aparece «credenciales inválidas», aunque la contraseña es correcta.', 'EN_ATENCION', 'NIVEL1', (CURRENT_DATE + -1 + TIME '17:50'), NULL);

INSERT INTO seguimiento_ticket (id_ticket, id_empleado, tipo_accion, nivel, comentario, fecha_hora) VALUES
  (254, 6, 'ATENCION', 'NIVEL1', 'Un técnico de Nivel 1 está revisando tu ticket.', (CURRENT_DATE + -75 + TIME '10:05')),
  (254, 6, 'RESOLUCION', 'NIVEL1', 'Liberamos espacio en el servidor del panel; ahora carga en pocos segundos.', (CURRENT_DATE + -74 + TIME '11:10')),
  (291, 5, 'ATENCION', 'NIVEL1', 'Un técnico de Nivel 1 está revisando tu ticket.', (CURRENT_DATE + -5 + TIME '09:00')),
  (291, 5, 'RESOLUCION', 'NIVEL1', 'Renovamos el certificado SSL de tiendacamila.com; ya carga con conexión segura.', (CURRENT_DATE + -5 + TIME '15:20')),
  (309, 6, 'ATENCION', 'NIVEL1', 'Revisamos el monitoreo del servidor de tu sitio.', (CURRENT_DATE + -10 + TIME '10:15')),
  (309, 6, 'ESCALAMIENTO', 'NIVEL1', 'Las caídas coinciden con picos de memoria del servidor. Se requiere revisión del Nivel 2.', (CURRENT_DATE + -9 + TIME '14:00')),
  (309, 7, 'ATENCION', 'NIVEL2', 'Un técnico de Nivel 2 está revisando tu ticket.', (CURRENT_DATE + -8 + TIME '09:20')),
  (309, 7, 'ESCALAMIENTO', 'NIVEL2', 'El disco del servidor físico presenta errores de lectura. Se requiere intervención de infraestructura.', (CURRENT_DATE + -7 + TIME '16:35')),
  (315, 5, 'ESCALAMIENTO', 'NIVEL1', 'El servicio MySQL no responde a reinicios desde el panel. Se requiere revisión del servidor.', (CURRENT_DATE + -7 + TIME '15:30')),
  (318, 5, 'ATENCION', 'NIVEL1', 'Revisamos los registros del servidor de tu sitio.', (CURRENT_DATE + -3 + TIME '09:02')),
  (318, 5, 'ESCALAMIENTO', 'NIVEL1', 'El error proviene de la configuración del servidor. Se requiere revisión del equipo de Nivel 2.', (CURRENT_DATE + -3 + TIME '16:15')),
  (324, 6, 'ATENCION', 'NIVEL1', 'Un técnico de Nivel 1 está revisando tu ticket.', (CURRENT_DATE + -1 + TIME '18:30'));

-- Historial: perfiles completados y modificados por la gestora de perfiles
INSERT INTO registro_auditoria (id_usuario, accion, entidad_afectada, detalle, fecha_hora) VALUES
  (2, 'COMPLETAR_PERFIL', 'Perfil#3', 'Perfil completado', (CURRENT_DATE + -380 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#4', 'Perfil completado', (CURRENT_DATE + -200 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#5', 'Perfil completado', (CURRENT_DATE + -360 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#6', 'Perfil completado', (CURRENT_DATE + -300 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#7', 'Perfil completado', (CURRENT_DATE + -500 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#8', 'Perfil completado', (CURRENT_DATE + -650 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#10', 'Perfil completado', (CURRENT_DATE + -540 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#11', 'Perfil completado', (CURRENT_DATE + -300 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#12', 'Perfil completado', (CURRENT_DATE + -420 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#13', 'Perfil completado', (CURRENT_DATE + -250 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#14', 'Perfil completado', (CURRENT_DATE + -90 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#16', 'Perfil completado', (CURRENT_DATE + -700 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#17', 'Perfil completado', (CURRENT_DATE + -800 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#18', 'Perfil completado', (CURRENT_DATE + -600 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#19', 'Perfil completado', (CURRENT_DATE + -330 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#20', 'Perfil completado', (CURRENT_DATE + -150 + TIME '09:30')),
  (2, 'COMPLETAR_PERFIL', 'Perfil#2', 'Perfil completado', (CURRENT_DATE + -400 + TIME '09:30')),
  (2, 'MODIFICAR_PERFIL', 'Perfil#7', 'Nivel 1 → Nivel 2', (CURRENT_DATE + -120 + TIME '10:00')),
  (2, 'MODIFICAR_PERFIL', 'Perfil#7', 'Teléfono actualizado', (CURRENT_DATE + -20 + TIME '11:20')),
  (2, 'MODIFICAR_PERFIL', 'Perfil#10', 'Plan: Plata → Oro, Periodicidad: Mensual → Trimestral', (CURRENT_DATE + -200 + TIME '15:00')),
  (2, 'MODIFICAR_PERFIL', 'Perfil#17', 'Dominios tramitados: 180 → 214', (CURRENT_DATE + -3 + TIME '17:40')),
  (2, 'INHABILITAR_PERFIL', 'Perfil#16', 'Perfil inhabilitado y cuenta suspendida · Origen: Solicitud del cliente · Referencia: Correo del cliente pidiendo la baja', (CURRENT_DATE + -60 + TIME '12:00'));

-- Los registros nuevos que cree el sistema siguen después de estos
SELECT setval(pg_get_serial_sequence('usuario', 'id_usuario'), (SELECT MAX(id_usuario) FROM usuario));
SELECT setval(pg_get_serial_sequence('perfil', 'id_perfil'), (SELECT MAX(id_perfil) FROM perfil));
SELECT setval(pg_get_serial_sequence('sitio_web', 'id_sitio'), (SELECT MAX(id_sitio) FROM sitio_web));
SELECT setval(pg_get_serial_sequence('medio_pago', 'id_medio_pago'), (SELECT MAX(id_medio_pago) FROM medio_pago));
SELECT setval(pg_get_serial_sequence('pago', 'id_pago'), (SELECT MAX(id_pago) FROM pago));
SELECT setval(pg_get_serial_sequence('comision', 'id_comision'), (SELECT MAX(id_comision) FROM comision));
SELECT setval(pg_get_serial_sequence('cheque', 'id_cheque'), (SELECT MAX(id_cheque) FROM cheque));
SELECT setval(pg_get_serial_sequence('solicitud_dominio', 'id_solicitud'), (SELECT MAX(id_solicitud) FROM solicitud_dominio));
SELECT setval(pg_get_serial_sequence('opcion_dominio', 'id_opcion'), (SELECT MAX(id_opcion) FROM opcion_dominio));
SELECT setval(pg_get_serial_sequence('dominio_tramitado', 'id_dominio'), (SELECT MAX(id_dominio) FROM dominio_tramitado));
SELECT setval(pg_get_serial_sequence('ticket', 'id_ticket'), (SELECT MAX(id_ticket) FROM ticket));
SELECT setval(pg_get_serial_sequence('seguimiento_ticket', 'id_seguimiento'), (SELECT MAX(id_seguimiento) FROM seguimiento_ticket));
SELECT setval(pg_get_serial_sequence('registro_auditoria', 'id_registro'), (SELECT MAX(id_registro) FROM registro_auditoria));
SELECT setval('folio_cheque_seq', 140);

COMMIT;
