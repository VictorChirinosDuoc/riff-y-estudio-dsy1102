CREATE DATABASE IF NOT EXISTS riff_estudio
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE riff_estudio;

DROP TABLE IF EXISTS postproducciones_audio;
DROP TABLE IF EXISTS mezclas_masterizacion;
DROP TABLE IF EXISTS grabaciones_pista;
DROP TABLE IF EXISTS sesiones_estudio;
DROP TABLE IF EXISTS clientes_productores;

CREATE TABLE clientes_productores (
    rut VARCHAR(15) NOT NULL,
    nombre_contacto VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    CONSTRAINT pk_clientes_productores PRIMARY KEY (rut),
    CONSTRAINT chk_cliente_rut_no_vacio CHECK (CHAR_LENGTH(TRIM(rut)) > 0),
    CONSTRAINT chk_cliente_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre_contacto)) > 0),
    CONSTRAINT chk_cliente_telefono_no_vacio CHECK (CHAR_LENGTH(TRIM(telefono)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sesiones_estudio (
    codigo CHAR(8) NOT NULL,
    tipo_sesion VARCHAR(20) NOT NULL,
    titulo_proyecto VARCHAR(140) NOT NULL,
    horas_estimadas INT NOT NULL,
    tarifa_base_hora DECIMAL(12,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    rut_cliente VARCHAR(15) NOT NULL,
    CONSTRAINT pk_sesiones_estudio PRIMARY KEY (codigo),
    CONSTRAINT fk_sesion_cliente FOREIGN KEY (rut_cliente)
        REFERENCES clientes_productores(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_sesion_codigo_formato CHECK (codigo REGEXP '^SES-[0-9]{4}$'),
    CONSTRAINT chk_sesion_tipo CHECK (tipo_sesion IN ('GRABACION', 'MEZCLA', 'POSTPRODUCCION')),
    CONSTRAINT chk_sesion_titulo_no_vacio CHECK (CHAR_LENGTH(TRIM(titulo_proyecto)) > 0),
    CONSTRAINT chk_sesion_horas CHECK (horas_estimadas BETWEEN 1 AND 24),
    CONSTRAINT chk_sesion_tarifa CHECK (tarifa_base_hora > 0),
    CONSTRAINT chk_sesion_estado CHECK (estado IN ('AGENDADA', 'EN_PROCESO', 'REVISION', 'ENTREGADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE grabaciones_pista (
    codigo_sesion CHAR(8) NOT NULL,
    cantidad_canales INT NOT NULL,
    requiere_bateria_acustica TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT pk_grabaciones_pista PRIMARY KEY (codigo_sesion),
    CONSTRAINT fk_grabacion_sesion FOREIGN KEY (codigo_sesion)
        REFERENCES sesiones_estudio(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_grabacion_canales CHECK (cantidad_canales BETWEEN 1 AND 64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mezclas_masterizacion (
    codigo_sesion CHAR(8) NOT NULL,
    cantidad_pistas INT NOT NULL,
    formato_entrega VARCHAR(20) NOT NULL,
    CONSTRAINT pk_mezclas_masterizacion PRIMARY KEY (codigo_sesion),
    CONSTRAINT fk_mezcla_sesion FOREIGN KEY (codigo_sesion)
        REFERENCES sesiones_estudio(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_mezcla_pistas CHECK (cantidad_pistas BETWEEN 1 AND 256),
    CONSTRAINT chk_mezcla_formato CHECK (formato_entrega IN ('WAV_24BIT', 'MP3_320', 'DOLBY_ATMOS'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE postproducciones_audio (
    codigo_sesion CHAR(8) NOT NULL,
    duracion_minutos INT NOT NULL,
    tipo_proyecto VARCHAR(20) NOT NULL,
    CONSTRAINT pk_postproducciones_audio PRIMARY KEY (codigo_sesion),
    CONSTRAINT fk_post_sesion FOREIGN KEY (codigo_sesion)
        REFERENCES sesiones_estudio(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_post_duracion CHECK (duracion_minutos BETWEEN 1 AND 180),
    CONSTRAINT chk_post_tipo CHECK (tipo_proyecto IN ('PODCAST', 'COMERCIAL', 'CORTOMETRAJE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO clientes_productores (rut, nombre_contacto, telefono) VALUES
    ('17.452.890-3', 'Camila Soto', '+56 9 8412 3310'),
    ('15.891.234-K', 'Diego Lagos', '+56 9 7721 9045'),
    ('18.230.671-9', 'Valentina Rojas', '+56 9 6190 4428');

INSERT INTO sesiones_estudio (codigo, tipo_sesion, titulo_proyecto, horas_estimadas, tarifa_base_hora, estado, rut_cliente) VALUES
    ('SES-1001', 'GRABACION', 'EP Acústico Invierno', 6, 35000.00, 'AGENDADA', '17.452.890-3'),
    ('SES-1002', 'MEZCLA', 'Single Nocturno', 4, 30000.00, 'EN_PROCESO', '15.891.234-K'),
    ('SES-1003', 'POSTPRODUCCION', 'Spot Lanzamiento Audio', 5, 32000.00, 'REVISION', '18.230.671-9');

INSERT INTO grabaciones_pista (codigo_sesion, cantidad_canales, requiere_bateria_acustica) VALUES
    ('SES-1001', 16, 1);

INSERT INTO mezclas_masterizacion (codigo_sesion, cantidad_pistas, formato_entrega) VALUES
    ('SES-1002', 48, 'WAV_24BIT');

INSERT INTO postproducciones_audio (codigo_sesion, duracion_minutos, tipo_proyecto) VALUES
    ('SES-1003', 30, 'COMERCIAL');
