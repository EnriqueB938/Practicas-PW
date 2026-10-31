-- ==============================================================================
-- 1. CREACIÓN DE TABLAS
-- ==============================================================================

-- JERARQUÍA DE TRABAJADORES
CREATE TABLE Trabajador (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(9) UNIQUE NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(255),
    fecha_alta DATE NOT NULL,
    tipo VARCHAR(20) NOT NULL -- 'ADMINISTRATIVO', 'MONITOR', 'VETERINARIO'
);

CREATE TABLE Administrativo (
    id_trabajador BIGINT PRIMARY KEY,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id) ON DELETE CASCADE
);

CREATE TABLE Monitor (
    id_trabajador BIGINT PRIMARY KEY,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id) ON DELETE CASCADE
);

-- Tabla auxiliar para los múltiples días disponibles de un monitor
CREATE TABLE Monitor_Disponibilidad (
    id_monitor BIGINT,
    dia_semana VARCHAR(15), -- 'Lunes', 'Martes', etc.
    PRIMARY KEY (id_monitor, dia_semana),
    FOREIGN KEY (id_monitor) REFERENCES Monitor(id_trabajador) ON DELETE CASCADE
);

CREATE TABLE Veterinario (
    id_trabajador BIGINT PRIMARY KEY,
    numero_colegiado VARCHAR(20) UNIQUE NOT NULL,
    FOREIGN KEY (id_trabajador) REFERENCES Trabajador(id) ON DELETE CASCADE
);

-- RECINTOS Y ANIMALES
CREATE TABLE Recinto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    ubicacion VARCHAR(100) NOT NULL,
    capacidad_maxima INT NOT NULL,
    capacidad_actual INT DEFAULT 0
);

CREATE TABLE Animal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_registro VARCHAR(15) UNIQUE NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(50),
    nombre VARCHAR(50) NOT NULL,
    edad INT,
    estado_salud VARCHAR(30) NOT NULL, -- 'SANO', 'REQUIERE_ATENCION_VETERINARIA'
    fecha_fallecimiento DATE,
    id_recinto BIGINT,
    id_veterinario BIGINT,
    FOREIGN KEY (id_recinto) REFERENCES Recinto(id) ON DELETE SET NULL,
    FOREIGN KEY (id_veterinario) REFERENCES Veterinario(id_trabajador) ON DELETE SET NULL
);

-- HISTORIAL E INGRESOS HOSPITALARIOS
CREATE TABLE HistorialClinico (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_animal BIGINT UNIQUE NOT NULL,
    FOREIGN KEY (id_animal) REFERENCES Animal(id) ON DELETE CASCADE
);

CREATE TABLE Ingreso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_historial BIGINT NOT NULL,
    fecha_llegada DATE NOT NULL,
    fecha_salida DATE,
    medicacion VARCHAR(255),
    FOREIGN KEY (id_historial) REFERENCES HistorialClinico(id) ON DELETE CASCADE
);

-- ADOPCIONES
CREATE TABLE Adoptante (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(9) UNIQUE NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(15) NOT NULL
);

CREATE TABLE Adopcion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_adopcion DATE NOT NULL,
    activa BOOLEAN DEFAULT TRUE,
    id_animal BIGINT NOT NULL,
    id_adoptante BIGINT NOT NULL,
    id_administrativo BIGINT NOT NULL,
    FOREIGN KEY (id_animal) REFERENCES Animal(id) ON DELETE CASCADE,
    FOREIGN KEY (id_adoptante) REFERENCES Adoptante(id) ON DELETE CASCADE,
    FOREIGN KEY (id_administrativo) REFERENCES Administrativo(id_trabajador) ON DELETE CASCADE
);

-- VISITAS Y CENTROS EDUCATIVOS
CREATE TABLE CentroEducativo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_centro VARCHAR(8) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    nombre_profesor VARCHAR(50) NOT NULL,
    apellidos_profesor VARCHAR(100) NOT NULL,
    email_profesor VARCHAR(100) NOT NULL
);

CREATE TABLE Visita (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_estudiantes INT NOT NULL,
    nivel_educativo VARCHAR(20) NOT NULL, -- 'INFANTIL', 'PRIMARIA', 'SECUNDARIA'
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE', -- 'PENDIENTE', 'FINALIZADA'
    id_centro BIGINT NOT NULL,
    id_monitor BIGINT,
    FOREIGN KEY (id_centro) REFERENCES CentroEducativo(id) ON DELETE CASCADE,
    FOREIGN KEY (id_monitor) REFERENCES Monitor(id_trabajador) ON DELETE SET NULL
);

-- Tabla auxiliar para los días preferibles de una solicitud de visita
CREATE TABLE Visita_DiaPreferible (
    id_visita BIGINT,
    dia_semana VARCHAR(15),
    PRIMARY KEY (id_visita, dia_semana),
    FOREIGN KEY (id_visita) REFERENCES Visita(id) ON DELETE CASCADE
);

-- ==============================================================================
-- 2. INSERCIÓN DE DATOS DE PRUEBA 
-- ==============================================================================

-- Insertar Trabajadores
INSERT INTO Trabajador (nombre, apellidos, dni, fecha_nacimiento, direccion, fecha_alta, tipo) VALUES 
('Laura', 'Gómez Pérez', '12345678A', '1990-05-14', 'Calle Cruz Conde, 12, Córdoba', '2023-01-10', 'VETERINARIO'),
('Carlos', 'Ruiz Ruiz', '87654321B', '1985-11-22', 'Avenida de Libia, 45, Córdoba', '2022-09-15', 'ADMINISTRATIVO'),
('Elena', 'Martínez Vega', '11223344C', '1995-03-08', 'Calle Foro Romano, 3, Córdoba', '2024-02-01', 'MONITOR'),
('Marcos', 'López Díaz', '44332211D', '1992-07-30', 'Ronda de los Tejares, 19, Córdoba', '2023-11-12', 'MONITOR');

-- Insertar Subtipos de Trabajador
INSERT INTO Veterinario (id_trabajador, numero_colegiado) VALUES (1, '1414-VET');
INSERT INTO Administrativo (id_trabajador) VALUES (2);
INSERT INTO Monitor (id_trabajador) VALUES (3), (4);

-- Insertar Disponibilidad de Monitores
INSERT INTO Monitor_Disponibilidad (id_monitor, dia_semana) VALUES 
(3, 'Lunes'), (3, 'Miércoles'), (3, 'Viernes'),
(4, 'Martes'), (4, 'Jueves');

-- Insertar Recintos
INSERT INTO Recinto (nombre, ubicacion, capacidad_maxima, capacidad_actual) VALUES 
('Zona Perros A', 'Nave Norte', 20, 2),
('Zona Gatos', 'Nave Sur', 15, 1),
('Cuarentena', 'Edificio Principal', 5, 1);

-- Insertar Animales
INSERT INTO Animal (codigo_registro, especie, raza, nombre, edad, estado_salud, fecha_fallecimiento, id_recinto, id_veterinario) VALUES 
('REG-2023-000001', 'Perro', 'Podenco Andaluz', 'Kira', 3, 'SANO', NULL, 1, 1),
('REG-2023-000002', 'Gato', 'Común Europeo', 'Misi', 1, 'REQUIERE_ATENCION_VETERINARIA', NULL, 3, 1),
('REG-2024-000003', 'Perro', 'Mastín', 'Toby', 5, 'SANO', NULL, 1, 1);

-- Insertar Historial e Ingresos
INSERT INTO HistorialClinico (id_animal) VALUES (1), (2), (3);

INSERT INTO Ingreso (id_historial, fecha_llegada, fecha_salida, medicacion) VALUES 
(2, '2024-10-15', NULL, 'Amoxicilina 50mg/12h y suero'),
(1, '2023-05-10', '2023-05-15', 'Desparasitación interna');

-- Insertar Adoptantes y Adopciones
INSERT INTO Adoptante (nombre, apellidos, dni, direccion, fecha_nacimiento, telefono) VALUES 
('Ana', 'Sánchez Gil', '99887766E', 'Calle Blanco Belmonte, 8, Córdoba', '1988-12-05', '600123456');

INSERT INTO Adopcion (fecha_adopcion, activa, id_animal, id_adoptante, id_administrativo) VALUES 
('2024-09-01', TRUE, 3, 1, 2);

-- Insertar Centros Educativos y Visitas
INSERT INTO CentroEducativo (codigo_centro, nombre, direccion, nombre_profesor, apellidos_profesor, email_profesor) VALUES 
('14001234', 'CEIP López Diéguez', 'Arroyo de San Andrés, 2, Córdoba', 'Marta', 'Fernández', 'marta.fernandez@ceip.es');

INSERT INTO Visita (numero_estudiantes, nivel_educativo, estado, id_centro, id_monitor) VALUES 
(25, 'PRIMARIA', 'PENDIENTE', 1, NULL),
(20, 'INFANTIL', 'FINALIZADA', 1, 4);

-- Insertar Días Preferibles para las Visitas
INSERT INTO Visita_DiaPreferible (id_visita, dia_semana) VALUES 
(1, 'Lunes'), (1, 'Martes'),
(2, 'Jueves');