-- =====================================================================
-- Bikeshop Manager - Script de datos de prueba
-- =====================================================================
-- Este script inserta un conjunto de datos de ejemplo para permitir
-- la evaluación de la aplicación sin necesidad de crear las entidades
-- manualmente.
--
-- REQUISITO PREVIO: la aplicación debe haberse arrancado al menos una
-- vez de la siguiente manera: 
-- 1. Arrancar el servidor.
-- 2. Arrancar el cliente.
-- 3. Intentar hacer login con credenciales cualquiera para que Hibernate genere automáticamente las tablas
--    mediante hbm2ddl.auto=update. Después, ejecutar este script en WorkBench.
--
-- Credenciales de los usuarios creados (todas con contraseña '1234'):
--   - admin   (ADMIN)
--   - carlos  (USER)
--   - laura   (USER)
-- =====================================================================
--
-- En el "USE" colocar el mismo nombre de la base de datos que se haya puesto en el config.properties de la aplicación.
USE `bikeshop-test`;

-- Desactivar comprobaciones de claves foráneas durante la carga
SET FOREIGN_KEY_CHECKS = 0;

-- Limpiar las tablas para evitar conflictos en ejecuciones repetidas
TRUNCATE TABLE work_order_lines;
TRUNCATE TABLE work_orders;
TRUNCATE TABLE bicycles;
TRUNCATE TABLE customers;
TRUNCATE TABLE pieces;
TRUNCATE TABLE labor_catalog;
TRUNCATE TABLE users;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
-- USUARIOS
-- =====================================================================
-- Contraseña de todos: 1234 (hasheada con BCrypt)
INSERT INTO users (user_id, name, firstSurname, secondSurname, username, hashedPassword, role) VALUES
(1, 'Administrador', 'del Sistema', '',         'admin',  '$2a$10$dPLwJl4XDB2pgnsBa1PnEuw7XF1QsBOp/5UBJ69tTL4.uSzj.1oDO', 'ADMIN'),
(2, 'Carlos',        'Pereira',     'Lopez',    'carlos', '$2a$10$8x0G9gdQd8CfBW4D2upSp.wYiElp3dLQTTh3UKj00APlIPyubFv72', 'USER'),
(3, 'Laura',         'Fernandez',   'Souto',    'laura',  '$2a$10$rX1OiPTzOnjMarZeosZW9.Csxz7xv8h6ZqtXwux0ukVebQ9gKRjVW', 'USER');

-- =====================================================================
-- CLIENTES
-- =====================================================================
INSERT INTO customers (customer_id, name, firstSurname, secondSurname, phoneNumber, email, address) VALUES
(1, 'Marta',   'Vazquez',  'Iglesias',  '+34611223344', 'marta.vazquez@example.com',  'Rua Real, 14, A Coruna'),
(2, 'Andres',  'Castro',   'Rodriguez', '+34622334455', 'andres.castro@example.com',  'Av. de Finisterre, 88, A Coruna'),
(3, 'Sofia',   'Lopez',    'Garcia',    '+34633445566', 'sofia.lopez@example.com',    'Rua Nova, 3, Culleredo'),
(4, 'Javier',  'Martinez', 'Soto',      '+34644556677', 'javier.martinez@example.com', 'Praza de Espana, 5, A Coruna'),
(5, 'Elena',   'Ruiz',     'Pena',      '+34655667788', 'elena.ruiz@example.com',     'Rua Compostela, 21, Oleiros'),
(6, 'Pablo',   'Diaz',     'Otero',     '+34666778899', 'pablo.diaz@example.com',     'Av. da Marina, 7, A Coruna'),
(7, 'Carmen',  'Sanchez',  'Blanco',    '+34677889900', 'carmen.sanchez@example.com', 'Rua do Sol, 12, Cambre'),
(8, 'Roberto', 'Gomez',    'Varela',    '+34688990011', 'roberto.gomez@example.com',  'Rua Picavia, 30, A Coruna');

-- =====================================================================
-- BICICLETAS
-- =====================================================================
INSERT INTO bicycles (bicycle_id, customer_id, brand, model, serialNumber, description, active) VALUES
(1,  1, 'Specialized', 'Allez Sport',          'WSBC123456A', 'Carretera, talla 54, color rojo',           1),
(2,  1, 'Orbea',       'Alma H30',             'WSBC123457B', 'Montana XC, talla M, color negro',          1),
(3,  2, 'Trek',        'Domane SL5',           'WSBC234567C', 'Carretera endurance, talla 56, gris',       1),
(4,  3, 'Cannondale',  'Topstone Carbon 4',    'WSBC345678D', 'Gravel, talla S, verde militar',            1),
(5,  4, 'Giant',       'Trance X 29',          'WSBC456789E', 'Enduro, talla L, color azul',               1),
(6,  4, 'BH',          'Atom Lynx 6',          'WSBC456790F', 'E-MTB, talla M, motor Brose, 2024',         1),
(7,  5, 'Scott',       'Addict RC 30',         'WSBC567891G', 'Carretera competicion, talla 52, blanca',   1),
(8,  6, 'Canyon',      'Grand Canyon 7',       'WSBC678912H', 'Montana hardtail, talla L, negro mate',     1),
(9,  7, 'Mondraker',   'Foxy Carbon RR',       'WSBC789123I', 'Enduro carbono, talla M, naranja',          1),
(10, 8, 'Merida',      'Scultura 4000',        'WSBC891234J', 'Carretera, talla 54, color azul electrico', 1);

-- =====================================================================
-- CATÁLOGO DE PIEZAS
-- =====================================================================
-- Nota: el id de pieza se asigna manualmente (sin AUTO_INCREMENT)
INSERT INTO pieces (piece_id, name, description, price, stock, active, version) VALUES
(1001, 'Camara 700x25c',                 'Camara de aire valvula Presta 48mm',          5.50,  40, 1, 0),
(1002, 'Camara 29 MTB',                  'Camara de aire 29x1.95-2.35 valvula Schrader', 6.90,  30, 1, 0),
(1003, 'Cubierta Continental GP5000',    'Cubierta carretera 700x25c plegable',         59.95, 12, 1, 0),
(1004, 'Cubierta Maxxis Minion DHF',     'Cubierta MTB 29x2.5 EXO TR',                  64.50, 10, 1, 0),
(1005, 'Cadena Shimano HG601',           'Cadena 11 velocidades 116 eslabones',         34.95, 18, 1, 0),
(1006, 'Cadena KMC X12',                 'Cadena 12 velocidades plata',                 39.00, 14, 1, 0),
(1007, 'Pastillas freno Shimano J04C',   'Pastillas metalicas con disipador',           28.50, 25, 1, 0),
(1008, 'Pastillas freno SRAM Code',      'Pastillas organicas para SRAM Code',          22.00, 20, 1, 0),
(1009, 'Cable freno acero inox',         'Cable de freno 1.6mm x 1700mm',                3.50, 50, 1, 0),
(1010, 'Funda cable freno',              'Funda exterior 5mm x 1m, negra',               2.20, 60, 1, 0),
(1011, 'Cable cambio acero inox',        'Cable cambio 1.2mm x 2100mm',                  3.20, 50, 1, 0),
(1012, 'Disco freno 160mm',              'Disco centerlock 160mm Shimano SM-RT70',      24.95, 16, 1, 0),
(1013, 'Disco freno 180mm',              'Disco centerlock 180mm Shimano SM-RT70',      27.50, 12, 1, 0),
(1014, 'Punos MTB lock-on',              'Par de punos con cierre, 130mm',              16.00, 22, 1, 0),
(1015, 'Cinta manillar carretera',       'Cinta de manillar de corcho, color negro',    14.95, 18, 1, 0),
(1016, 'Pinza pedales Shimano SPD',      'Par de pedales automaticos PD-M520',          39.95,  8, 1, 0),
(1017, 'Sillin Selle Italia X3',         'Sillin de carretera unisex',                  44.00, 10, 1, 0),
(1018, 'Tija telescopica 31.6 150mm',    'Tija dropper interna 150mm de recorrido',    149.00,  5, 1, 0),
(1019, 'Bateria E-bike Brose 630Wh',     'Bateria de repuesto compatible Brose Drive S',759.00,  2, 1, 0),
(1020, 'Plato 32T Direct Mount',         'Plato monoplato 32 dientes acero',            29.95, 12, 1, 0);

-- =====================================================================
-- CATÁLOGO DE PRESTACIONES (MANO DE OBRA)
-- =====================================================================
INSERT INTO labor_catalog (labor_id, name, description, standardTime, price, active) VALUES
(1, 'Puesta a punto basica',        'Revision general, ajuste de cambios y frenos, comprobacion de tornilleria', 45,  35.00, 1),
(2, 'Puesta a punto completa',      'Limpieza, engrase de transmision, ajustes y revision profunda',            90,  65.00, 1),
(3, 'Cambio de cubierta',           'Desmontaje y montaje de una cubierta con camara',                          20,  12.00, 1),
(4, 'Sangrado de frenos hidraulicos','Purga completa de circuito hidraulico, un freno',                         40,  28.00, 1),
(5, 'Sustitucion de cadena',        'Cambio de cadena y verificacion de desgaste de la transmision',            25,  15.00, 1),
(6, 'Centrado de rueda',            'Centrado y equilibrado de una rueda en el potro',                          30,  18.00, 1),
(7, 'Ajuste de cambios',            'Ajuste del desviador trasero y delantero',                                 20,  12.00, 1),
(8, 'Montaje de bicicleta nueva',   'Montaje de bici procedente de caja: ruedas, manillar, pedales',            60,  45.00, 1),
(9, 'Cambio de pastillas de freno', 'Sustitucion de pastillas en una pinza',                                    15,  10.00, 1),
(10,'Diagnostico de E-bike',        'Conexion al sistema, lectura de errores y diagnostico',                    30,  25.00, 1),
(11,'Cambio de cables y fundas',    'Sustitucion de cables y fundas completos de cambios o frenos',             40,  22.00, 1),
(12,'Lavado y desengrase',          'Lavado profesional y desengrase de transmision',                           30,  18.00, 1);

-- =====================================================================
-- ENCARGOS
-- =====================================================================


INSERT INTO work_orders (workorder_id, customer_id, bicycle_id, user_id, creationTime, estimatedDate, estimatedTime, status, comments, totalPrice, version) VALUES
-- SEMANA DEL 1 AL 7 DE JUNIO (encargos ya finalizados)
(1, 1, 1, 2, '2026-05-28 10:15:00', '2026-06-03', 65,  'FINISHED',  'Cliente quiere todo listo antes de la marcha del fin de semana', 80.45, 0),
(2, 3, 4, 3, '2026-05-30 16:30:00', '2026-06-05', 70,  'FINISHED',  'Gravel para ruta larga, revisar especialmente la transmision',   95.40, 0),

-- SEMANA DEL 8 AL 14 DE JUNIO (semana de evaluacion - encargos en distintos estados)
(3, 2, 3, 2, '2026-06-02 09:00:00', '2026-06-08', 90,  'FINISHED',  'Carretera para temporada de marchas',                            123.85, 0),
(4, 5, 7, 3, '2026-06-04 11:20:00', '2026-06-09', 45,  'IN_REPAIR', 'Solo ajustes y revision general',                                47.00, 0),
(5, 4, 5, 2, '2026-06-05 14:45:00', '2026-06-10', 60,  'IN_REPAIR', 'Enduro con problemas en suspension delantera',                   90.50, 0),
(6, 6, 8, 3, '2026-06-06 12:00:00', '2026-06-11', 105, 'IN_REPAIR', 'Cambio de cubiertas y revision completa',                       186.40, 0),
(7, 7, 9, 2, '2026-06-08 10:30:00', '2026-06-12', 55,  'CREATED',   'Recogida programada el sabado por la manana',                    52.50, 0),
(8, 1, 2, 3, '2026-06-09 09:15:00', '2026-06-13', 75,  'CREATED',   'Pendiente de confirmar disponibilidad de pieza',                 99.95, 0),
(9, 4, 6, 2, '2026-06-09 17:00:00', '2026-06-13', 30,  'CREATED',   'E-bike, diagnostico de error en pantalla',                       25.00, 0),
(10,8, 10,3, '2026-06-10 11:00:00', '2026-06-14', 65,  'CREATED',   'Cliente nuevo, quiere puesta a punto y cinta nueva',             79.95, 0),

-- SEMANA DEL 15 AL 21 DE JUNIO
(11, 2, 3, 2, '2026-06-10 16:00:00', '2026-06-17', 40, 'CREATED',   'Segunda revision tras la marcha del fin de semana anterior',    52.00, 0),
(12, 5, 7, 3, '2026-06-11 10:00:00', '2026-06-18', 90, 'CREATED',   'Puesta a punto completa antes de las vacaciones',               65.00, 0),
(13, 3, 4, 2, '2026-06-12 14:30:00', '2026-06-20', 60, 'CREATED',   'Cambio de pastillas y centrado de rueda trasera',               48.00, 0),

-- SEMANA DEL 22 AL 28 DE JUNIO
(14, 6, 8, 3, '2026-06-13 09:45:00', '2026-06-24', 45, 'CREATED',   'Solo ajuste de cambios, sin urgencia',                          12.00, 0),
(15, 7, 9, 2, '2026-06-13 17:30:00', '2026-06-26', 90, 'CREATED',   'Sangrado de los dos frenos y cambio de pastillas',              76.00, 0);

-- =====================================================================
-- LÍNEAS DE LOS ENCARGOS
-- =====================================================================

INSERT INTO work_order_lines (work_order_line_id, workorder_id, piece_id, labor_id, quantity, unitPrice, time) VALUES
-- Encargo 1: Puesta a punto basica + 2 camaras
(1, 1, NULL, 1,    1, 35.00, 45),
(2, 1, 1001, NULL, 2,  5.50,  0),
(3, 1, NULL, 12,   1, 18.00, 30),

-- Encargo 2: Puesta a punto completa + cadena
(4, 2, NULL, 2,    1, 65.00, 90),
(5, 2, 1005, NULL, 1, 34.95,  0),

-- Encargo 3: Puesta a punto completa + cinta manillar + sangrado de un freno
(6, 3, NULL, 2,    1, 65.00, 90),
(7, 3, 1015, NULL, 1, 14.95,  0),
(8, 3, NULL, 4,    1, 28.00, 40),
(9, 3, 1007, NULL, 1, 28.50,  0),

-- Encargo 4: Puesta a punto basica
(10, 4, NULL, 1, 1, 35.00, 45),
(11, 4, NULL, 7, 1, 12.00, 20),

-- Encargo 5: Diagnostico + ajustes (problema suspension)
(12, 5, NULL, 1, 1, 35.00, 45),
(13, 5, NULL, 7, 1, 12.00, 20),
(14, 5, 1014, NULL, 1, 16.00, 0),
(15, 5, NULL, 6, 1, 18.00, 30),
(16, 5, 1009, NULL, 1, 3.50, 0),

-- Encargo 6: Cambio de 2 cubiertas + puesta a punto completa
(17, 6, NULL, 3,    2, 12.00, 20),
(18, 6, 1004, NULL, 2, 64.50,  0),
(19, 6, NULL, 2,    1, 65.00, 90),
(20, 6, 1002, NULL, 2,  6.90,  0),

-- Encargo 7: Ajuste de cambios + cambio de pastillas
(21, 7, NULL, 7, 1, 12.00, 20),
(22, 7, NULL, 9, 1, 10.00, 15),
(23, 7, 1008, NULL, 1, 22.00, 0),
(24, 7, NULL, 5, 1, 15.00, 25),

-- Encargo 8: Sustitucion cadena + puesta a punto basica + cinta manillar
(25, 8, NULL, 1, 1, 35.00, 45),
(26, 8, NULL, 5, 1, 15.00, 25),
(27, 8, 1005, NULL, 1, 34.95, 0),
(28, 8, 1015, NULL, 1, 14.95, 0),

-- Encargo 9: Diagnostico de E-bike
(29, 9, NULL, 10, 1, 25.00, 30),

-- Encargo 10: Puesta a punto completa + cinta manillar
(30, 10, NULL, 2, 1, 65.00, 90),
(31, 10, 1015, NULL, 1, 14.95, 0),

-- Encargo 11: Puesta a punto basica + centrado rueda
(32, 11, NULL, 1, 1, 35.00, 45),
(33, 11, 1015, NULL, 1, 14.95, 0),
(34, 11, NULL, 6, 1, 18.00, 30),

-- Encargo 12: Puesta a punto completa
(35, 12, NULL, 2, 1, 65.00, 90),

-- Encargo 13: Cambio pastillas + centrado rueda
(36, 13, NULL, 9, 1, 10.00, 15),
(37, 13, 1008, NULL, 1, 22.00, 0),
(38, 13, NULL, 6, 1, 18.00, 30),

-- Encargo 14: Ajuste de cambios
(39, 14, NULL, 7, 1, 12.00, 20),

-- Encargo 15: Sangrado dos frenos + dos juegos de pastillas
(40, 15, NULL, 4, 2, 28.00, 40),
(41, 15, 1007, NULL, 2, 28.50, 0);

-- =====================================================================
-- FIN DEL SCRIPT
-- =====================================================================
