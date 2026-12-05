-- HemoTN Lite : création de la base (MySQL 8)
DROP DATABASE IF EXISTS hemotn_lite;
CREATE DATABASE hemotn_lite CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hemotn_lite;

CREATE TABLE centre (
                        id     BIGINT AUTO_INCREMENT PRIMARY KEY,
                        code   VARCHAR(20)  NOT NULL UNIQUE,
                        nom    VARCHAR(120) NOT NULL,
                        ville  VARCHAR(50)  NOT NULL
);

CREATE TABLE poche (
                       id                BIGINT AUTO_INCREMENT PRIMARY KEY,
                       numero            VARCHAR(10) NOT NULL UNIQUE,
                       groupe_sanguin    VARCHAR(3)  NOT NULL,
                       volume            INT         NOT NULL,
                       date_prelevement  DATE        NOT NULL,
                       date_peremption   DATE        NOT NULL,
                       statut            VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
                       centre_id         BIGINT      NOT NULL,
                       CONSTRAINT fk_poche_centre FOREIGN KEY (centre_id) REFERENCES centre(id),
                       CONSTRAINT ck_poche_groupe CHECK (groupe_sanguin IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
                       CONSTRAINT ck_poche_volume CHECK (volume BETWEEN 250 AND 500),
                       CONSTRAINT ck_poche_statut CHECK (statut IN ('DISPONIBLE','UTILISEE'))
);