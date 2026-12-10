DROP DATABASE IF EXISTS ecolat;
CREATE DATABASE ecolat CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE ecolat;


CREATE TABLE tipo_reporte (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_tipo_reporte PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_reporte_descripcion UNIQUE (descripcion)
);

CREATE TABLE economista_jefe (
    documento        VARCHAR(20)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_economista_jefe PRIMARY KEY (documento)
);

-- Reportes de indicadores económicos.
-- tonelaje y volatilidad se usan solo en exportaciones de commodities;
-- variacion_interanual y regimen_cambiario, solo en indicadores inflacionarios;
-- capacidad_carga y aduanas_conectadas, solo en corredores bioceánicos.
CREATE TABLE reporte (
    id                    INT            NOT NULL AUTO_INCREMENT,
    id_tipo               INT            NOT NULL,
    codigo_bitacora       VARCHAR(10)    NOT NULL,
    codigo_pais           VARCHAR(3)     NOT NULL,
    sector                VARCHAR(80)    NOT NULL,
    anio_fiscal           INT            NOT NULL,
    volumen_comercial     DECIMAL(14,2)  NOT NULL,
    estado                VARCHAR(20)    NOT NULL,
    documento_economista  VARCHAR(20)    NOT NULL,
    tonelaje              DECIMAL(9,2)   NULL,
    volatilidad           VARCHAR(10)    NULL,
    variacion_interanual  DECIMAL(5,2)   NULL,
    regimen_cambiario     VARCHAR(12)    NULL,
    capacidad_carga       DECIMAL(9,2)   NULL,
    aduanas_conectadas    INT            NULL,
    CONSTRAINT pk_reporte PRIMARY KEY (id),
    CONSTRAINT uq_reporte_bitacora UNIQUE (codigo_bitacora),
    CONSTRAINT fk_reporte_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_reporte (id_tipo),
    CONSTRAINT fk_reporte_economista FOREIGN KEY (documento_economista)
        REFERENCES economista_jefe (documento),
    CONSTRAINT ck_reporte_anio CHECK (anio_fiscal >= 1990),
    CONSTRAINT ck_reporte_volumen CHECK (volumen_comercial >= 0),
    CONSTRAINT ck_reporte_estado CHECK (estado IN
        ('RECOPILADO', 'EN_AUDITORIA', 'EN_PROYECCION', 'FINALIZADO')),
    CONSTRAINT ck_reporte_tonelaje CHECK (tonelaje > 0 AND tonelaje <= 250000),
    CONSTRAINT ck_reporte_volatilidad CHECK (volatilidad IN ('ESTABLE', 'MODERADA', 'CRITICA')),
    CONSTRAINT ck_reporte_variacion CHECK (variacion_interanual BETWEEN 0.5 AND 300),
    CONSTRAINT ck_reporte_regimen CHECK (regimen_cambiario IN ('FIJO', 'FLOTANTE', 'DOLARIZADO')),
    CONSTRAINT ck_reporte_capacidad CHECK (capacidad_carga > 0 AND capacidad_carga <= 120000),
    CONSTRAINT ck_reporte_aduanas CHECK (aduanas_conectadas BETWEEN 1 AND 4)
);

INSERT INTO tipo_reporte (id_tipo, descripcion) VALUES (1, 'Exportación de Commodities');
INSERT INTO tipo_reporte (id_tipo, descripcion) VALUES (2, 'Indicador Inflacionario (IPC)');
INSERT INTO tipo_reporte (id_tipo, descripcion) VALUES (3, 'Corredor Bioceánico');
