SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS visitas_asignadas;
DROP TABLE IF EXISTS solicitudes_dias;
DROP TABLE IF EXISTS solicitudes_visita;
DROP TABLE IF EXISTS centros_educativos;
DROP TABLE IF EXISTS disponibilidad_monitores;
DROP TABLE IF EXISTS Adopcion;
DROP TABLE IF EXISTS Adoptante;
DROP TABLE IF EXISTS Ingreso;
DROP TABLE IF EXISTS HistorialClinico;
DROP TABLE IF EXISTS Animal;
DROP TABLE IF EXISTS Recinto;
DROP TABLE IF EXISTS administrativos;
DROP TABLE IF EXISTS veterinarios;
DROP TABLE IF EXISTS monitores;
DROP TABLE IF EXISTS trabajadores;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE administrativos 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(15) UNIQUE NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    password VARCHAR(50) NOT NULL DEFAULT '1234',
    fecha_alta DATE NOT NULL
);

CREATE TABLE veterinarios 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(15) UNIQUE NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    numero_colegiado VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL DEFAULT '1234',
    fecha_alta DATE NOT NULL,
    fecha_baja DATE DEFAULT NULL
);

CREATE TABLE monitores 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(15) UNIQUE NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    password VARCHAR(50) NOT NULL DEFAULT '1234',
    fecha_alta DATE NOT NULL,
    fecha_baja DATE DEFAULT NULL
);

CREATE TABLE disponibilidad_monitores 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    monitor_id BIGINT NOT NULL,
    dia VARCHAR(15) NOT NULL,
    FOREIGN KEY (monitor_id) REFERENCES monitores(id) ON DELETE CASCADE
);

CREATE TABLE Recinto 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(150) NOT NULL,
    capacidad_maxima INT NOT NULL,
    capacidad_actual INT DEFAULT 0
);

CREATE TABLE Animal 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_registro VARCHAR(15) UNIQUE NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(50) DEFAULT NULL,
    nombre VARCHAR(50) NOT NULL,
    edad INT NOT NULL,
    estado_salud VARCHAR(50) NOT NULL,
    id_recinto BIGINT DEFAULT NULL,
    fecha_fallecimiento DATE DEFAULT NULL,
    FOREIGN KEY (id_recinto) REFERENCES Recinto(id) ON DELETE SET NULL
);

CREATE TABLE HistorialClinico 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_animal BIGINT NOT NULL,
    id_veterinario BIGINT DEFAULT NULL,
    FOREIGN KEY (id_animal) REFERENCES Animal(id) ON DELETE CASCADE,
    FOREIGN KEY (id_veterinario) REFERENCES veterinarios(id) ON DELETE SET NULL
);

CREATE TABLE Ingreso 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_historial BIGINT NOT NULL,
    fecha_llegada DATE NOT NULL,
    fecha_salida DATE DEFAULT NULL,
    medicacion VARCHAR(255) DEFAULT NULL,
    FOREIGN KEY (id_historial) REFERENCES HistorialClinico(id) ON DELETE CASCADE
);

CREATE TABLE Adoptante 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(15) UNIQUE NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE Adopcion 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_adopcion DATE NOT NULL,
    activa TINYINT(1) DEFAULT 1,
    id_animal BIGINT NOT NULL,
    id_adoptante BIGINT NOT NULL,
    id_administrativo BIGINT NOT NULL,
    FOREIGN KEY (id_animal) REFERENCES Animal(id) ON DELETE CASCADE,
    FOREIGN KEY (id_adoptante) REFERENCES Adoptante(id) ON DELETE CASCADE,
    FOREIGN KEY (id_administrativo) REFERENCES administrativos(id) ON DELETE CASCADE
);

CREATE TABLE centros_educativos 
(
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    profesor_nombre VARCHAR(50) NOT NULL,
    profesor_apellidos VARCHAR(100) NOT NULL,
    profesor_email VARCHAR(100) NOT NULL
);

CREATE TABLE solicitudes_visita 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_centro VARCHAR(8) NOT NULL,
    numero_estudiantes INT NOT NULL,
    nivel_educativo VARCHAR(50) NOT NULL,
    estado VARCHAR(20) DEFAULT 'PENDIENTE',
    FOREIGN KEY (codigo_centro) REFERENCES centros_educativos(codigo) ON DELETE CASCADE
);

CREATE TABLE solicitudes_dias 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solicitud_id BIGINT NOT NULL,
    dia VARCHAR(15) NOT NULL,
    FOREIGN KEY (solicitud_id) REFERENCES solicitudes_visita(id) ON DELETE CASCADE
);

CREATE TABLE visitas_asignadas 
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solicitud_id BIGINT NOT NULL,
    monitor_id BIGINT NOT NULL,
    dia_asignado VARCHAR(15) NOT NULL,
    estado VARCHAR(20) DEFAULT 'ACTIVA',
    FOREIGN KEY (solicitud_id) REFERENCES solicitudes_visita(id) ON DELETE CASCADE,
    FOREIGN KEY (monitor_id) REFERENCES monitores(id) ON DELETE CASCADE
);

INSERT INTO administrativos (dni, nombre, apellidos, fecha_nacimiento, direccion, password, fecha_alta) VALUES
('11111111A', 'Ana', 'García', '1985-05-12', 'Calle Real 1', '1234', '2020-01-10');

INSERT INTO monitores (dni, nombre, apellidos, fecha_nacimiento, direccion, password, fecha_alta) VALUES
('22222222B', 'Carlos', 'López', '1990-08-22', 'Avenida Sur 2', '1234', '2021-03-15'),
('33333333C', 'Elena', 'Martínez', '1992-11-05', 'Plaza Mayor 3', '1234', '2022-06-20');

INSERT INTO veterinarios (dni, nombre, apellidos, fecha_nacimiento, direccion, numero_colegiado, password, fecha_alta) VALUES
('44444444D', 'David', 'Sánchez', '1982-02-18', 'Calle Norte 4', 'VET-12345', '1234', '2019-09-01');

INSERT INTO disponibilidad_monitores (monitor_id, dia) VALUES
(1, 'LUNES'), (1, 'MARTES'),
(2, 'MIERCOLES'), (2, 'JUEVES'), (2, 'VIERNES');

INSERT INTO Recinto (nombre, ubicacion, capacidad_maxima, capacidad_actual) VALUES
('Zona Perros A', 'Sector Norte', 20, 2),
('Zona Gatos B', 'Sector Sur', 30, 1),
('Hospital Veterinario', 'Edificio Central', 10, 1);

INSERT INTO Animal (codigo_registro, especie, raza, nombre, edad, estado_salud, id_recinto) VALUES
('PER-00000000001', 'Perro', 'Labrador', 'Max', 3, 'SANO', 1),
('GAT-00000000002', 'Gato', 'Siamés', 'Luna', 2, 'SANO', 2),
('PER-00000000003', 'Perro', 'Mestizo', 'Rocky', 5, 'REQUIERE_ATENCION_VETERINARIA', 3);

INSERT INTO HistorialClinico (id_animal, id_veterinario) VALUES
(1, NULL),
(2, NULL),
(3, 1);

INSERT INTO Ingreso (id_historial, fecha_llegada, fecha_salida, medicacion) VALUES
(3, '2026-11-01', NULL, 'Antibiótico 50mg/día');

INSERT INTO Adoptante (dni, nombre, apellidos, direccion, fecha_nacimiento, telefono) VALUES
('99999999Z', 'Laura', 'Fernández', 'Calle Nueva 10', '1995-07-30', '600123456');

INSERT INTO Adopcion (fecha_adopcion, activa, id_animal, id_adoptante, id_administrativo) VALUES
('2026-11-10', 1, 1, 1, 1);

INSERT INTO centros_educativos (codigo, nombre, direccion, profesor_nombre, profesor_apellidos, profesor_email) VALUES
('CEN-1234', 'CEIP Góngora', 'Calle Colegios 5', 'María', 'Ruiz', 'mruiz@ceip.es');

INSERT INTO solicitudes_visita (codigo_centro, numero_estudiantes, nivel_educativo, estado) VALUES
('CEN-1234', 25, 'PRIMARIA', 'PENDIENTE');

INSERT INTO solicitudes_dias (solicitud_id, dia) VALUES
(1, 'LUNES'), (1, 'MARTES');