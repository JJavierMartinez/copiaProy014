CREATE TABLE coche (
    id BIGINT NOT NULL,
    plaza_actual_id BIGINT UNIQUE,
    plaza_asignada_id BIGINT UNIQUE,
    marca VARCHAR(255),
    matricula VARCHAR(255),
    modelo VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE multa (
    fecha DATE,
    monto FLOAT8 NOT NULL,
    numero_de_dias INTEGER NOT NULL,
    coche_id BIGINT NOT NULL,
    id BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE plaza (
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    coche_id BIGINT UNIQUE,
    id BIGINT NOT NULL,
    descripcion VARCHAR(255),
    ubicacion VARCHAR(255),
    PRIMARY KEY (id)
);

ALTER TABLE coche 
    ADD CONSTRAINT FK10g7x9guimjvyd5g7qrobjiw 
    FOREIGN KEY (plaza_actual_id) 
    REFERENCES plaza;

ALTER TABLE coche 
    ADD CONSTRAINT FKajarvsgjgeayh1msr14p8j2hg 
    FOREIGN KEY (plaza_asignada_id) 
    REFERENCES plaza;

ALTER TABLE multa 
    ADD CONSTRAINT FKg4umidcgcbsax6t8urvuv674f 
    FOREIGN KEY (coche_id) 
    REFERENCES coche;

ALTER TABLE plaza 
    ADD CONSTRAINT FKemy8qmh4uk17hcex149latnm9 
    FOREIGN KEY (coche_id) 
    REFERENCES coche;

