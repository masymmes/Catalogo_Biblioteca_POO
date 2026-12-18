DROP DATABASE IF EXISTS biblioteca;
CREATE DATABASE biblioteca;
USE biblioteca;

CREATE TABLE tipo_material (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_tipo)
);

-- paginas es solo para libro y numero_edicion solo para revista
CREATE TABLE material (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    titulo VARCHAR(150) NOT NULL,
    id_tipo INT NOT NULL,
    paginas INT NULL,
    numero_edicion INT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (id_tipo) REFERENCES tipo_material (id_tipo),
    CHECK (paginas > 0),
    CHECK (numero_edicion > 0)
);

INSERT INTO tipo_material VALUES (1, 'Libro');
INSERT INTO tipo_material VALUES (2, 'Revista');

INSERT INTO material (codigo, titulo, id_tipo, paginas, numero_edicion) VALUES ('A-01', 'El bosque', 1, 120, NULL);
INSERT INTO material (codigo, titulo, id_tipo, paginas, numero_edicion) VALUES ('B-02', 'Ciencia joven', 2, NULL, 24);
INSERT INTO material (codigo, titulo, id_tipo, paginas, numero_edicion) VALUES ('A-03', 'Cuentos de la selva', 1, 96, NULL);
INSERT INTO material (codigo, titulo, id_tipo, paginas, numero_edicion) VALUES ('B-04', 'Revista de geografia', 2, NULL, 7);
