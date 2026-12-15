CREATE DATABASE IF NOT EXISTS cine_en_casa;
USE cine_en_casa;

DROP TABLE IF EXISTS arriendo;
DROP TABLE IF EXISTS pelicula;

CREATE TABLE pelicula (
    codigo VARCHAR(10) PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    genero VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    precio_base DECIMAL(10,2) NOT NULL,
    tipo ENUM('FISICA','ONLINE') NOT NULL,
    formato VARCHAR(20) NULL,
    stock INT NULL,
    calidad VARCHAR(10) NULL,
    horas_acceso INT NULL
);

CREATE TABLE arriendo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_pelicula VARCHAR(10) NOT NULL,
    cliente VARCHAR(100) NOT NULL,
    fecha DATE NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (codigo_pelicula) REFERENCES pelicula(codigo)
);

INSERT INTO pelicula VALUES
('P001','El Padrino','Drama',1972,2000,'FISICA','Blu-ray',3,NULL,NULL),
('P002','Toy Story','Animación',1995,1500,'FISICA','DVD',5,NULL,NULL),
('P003','Interestelar','Ciencia ficción',2014,2500,'ONLINE',NULL,NULL,'4K',72),
('P004','Coco','Animación',2017,1800,'ONLINE',NULL,NULL,'HD',48);
