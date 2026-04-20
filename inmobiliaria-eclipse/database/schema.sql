-- =====================================================
-- INMOBILIARIA — schema.sql
-- Ejecutar primero en phpMyAdmin (XAMPP)
-- =====================================================

CREATE DATABASE IF NOT EXISTS inmobiliaria
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE inmobiliaria;

CREATE TABLE provincia (
    id_provincia INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL
);

CREATE TABLE municipio (
    id_municipio INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(150) NOT NULL,
    codigo_postal VARCHAR(10),
    id_provincia INT NOT NULL,
    CONSTRAINT fk_mun_prov FOREIGN KEY (id_provincia) REFERENCES provincia(id_provincia)
);

CREATE TABLE tipo_inmueble (
    id_tipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL
);

CREATE TABLE operacion (
    id_operacion INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(50) NOT NULL
);

CREATE TABLE usuario (
    id_usuario  INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apellidos   VARCHAR(150),
    correo      VARCHAR(150) UNIQUE NOT NULL,
    contrasena  VARCHAR(255) NOT NULL,
    telefono    VARCHAR(20),
    rol         VARCHAR(20) NOT NULL DEFAULT 'COMPRADOR',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rol CHECK (rol IN ('ADMIN','ANUNCIANTE','COMPRADOR'))
);

CREATE TABLE inmueble (
    id_inmueble   INT AUTO_INCREMENT PRIMARY KEY,
    titulo        VARCHAR(255) NOT NULL,
    descripcion   TEXT,
    precio        DECIMAL(12,2) NOT NULL,
    superficie_m2 INT NOT NULL,
    habitaciones  INT DEFAULT 0,
    banos         INT DEFAULT 0,
    garaje        TINYINT(1) DEFAULT 0,
    piscina       TINYINT(1) DEFAULT 0,
    ascensor      TINYINT(1) DEFAULT 0,
    estado        VARCHAR(20) DEFAULT 'disponible',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_usuario    INT NOT NULL,
    id_municipio  INT NOT NULL,
    id_tipo       INT NOT NULL,
    id_operacion  INT NOT NULL,
    CONSTRAINT fk_inm_usuario   FOREIGN KEY (id_usuario)   REFERENCES usuario(id_usuario),
    CONSTRAINT fk_inm_municipio FOREIGN KEY (id_municipio) REFERENCES municipio(id_municipio),
    CONSTRAINT fk_inm_tipo      FOREIGN KEY (id_tipo)      REFERENCES tipo_inmueble(id_tipo),
    CONSTRAINT fk_inm_operacion FOREIGN KEY (id_operacion) REFERENCES operacion(id_operacion),
    CONSTRAINT chk_estado CHECK (estado IN ('disponible','vendido','alquilado','reservado'))
);

CREATE TABLE imagen (
    id_imagen    INT AUTO_INCREMENT PRIMARY KEY,
    url          VARCHAR(500) NOT NULL,
    es_principal TINYINT(1) DEFAULT 0,
    orden        INT DEFAULT 0,
    id_inmueble  INT NOT NULL,
    CONSTRAINT fk_img_inmueble FOREIGN KEY (id_inmueble)
        REFERENCES inmueble(id_inmueble) ON DELETE CASCADE
);

CREATE TABLE favorito (
    id_favorito INT AUTO_INCREMENT PRIMARY KEY,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_usuario  INT NOT NULL,
    id_inmueble INT NOT NULL,
    UNIQUE KEY uq_fav (id_usuario, id_inmueble),
    CONSTRAINT fk_fav_usuario  FOREIGN KEY (id_usuario)  REFERENCES usuario(id_usuario)  ON DELETE CASCADE,
    CONSTRAINT fk_fav_inmueble FOREIGN KEY (id_inmueble) REFERENCES inmueble(id_inmueble) ON DELETE CASCADE
);

CREATE TABLE mensaje (
    id_mensaje  INT AUTO_INCREMENT PRIMARY KEY,
    contenido   TEXT NOT NULL,
    leido       TINYINT(1) DEFAULT 0,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_usuario  INT NOT NULL,
    id_inmueble INT NOT NULL,
    CONSTRAINT fk_msj_usuario  FOREIGN KEY (id_usuario)  REFERENCES usuario(id_usuario)  ON DELETE CASCADE,
    CONSTRAINT fk_msj_inmueble FOREIGN KEY (id_inmueble) REFERENCES inmueble(id_inmueble) ON DELETE CASCADE
);

-- ── Vistas ────────────────────────────────────────────────────

CREATE OR REPLACE VIEW vista_catalogo_inmuebles AS
SELECT i.id_inmueble, i.titulo, i.precio, i.superficie_m2,
       i.habitaciones, i.banos, i.garaje, i.piscina, i.ascensor, i.estado,
       ti.nombre AS tipo, op.nombre AS operacion,
       m.nombre  AS municipio, p.nombre AS provincia,
       u.nombre  AS anunciante, u.telefono,
       (SELECT img.url FROM imagen img
        WHERE img.id_inmueble = i.id_inmueble AND img.es_principal = 1 LIMIT 1) AS imagen_principal
FROM inmueble i
JOIN tipo_inmueble ti ON ti.id_tipo      = i.id_tipo
JOIN operacion     op ON op.id_operacion = i.id_operacion
JOIN municipio      m ON m.id_municipio  = i.id_municipio
JOIN provincia      p ON p.id_provincia  = m.id_provincia
JOIN usuario        u ON u.id_usuario    = i.id_usuario
WHERE i.estado = 'disponible';

CREATE OR REPLACE VIEW vista_mensajes_detalle AS
SELECT ms.id_mensaje, ms.contenido, ms.leido, ms.created_at,
       u.nombre  AS remitente, u.correo AS email_remitente,
       i.titulo  AS titulo_inmueble, i.id_inmueble
FROM mensaje  ms
JOIN usuario  u ON u.id_usuario  = ms.id_usuario
JOIN inmueble i ON i.id_inmueble = ms.id_inmueble;

-- ── Funciones ─────────────────────────────────────────────────

DELIMITER //

CREATE FUNCTION precio_por_m2(p_id INT)
RETURNS DECIMAL(10,2)
DETERMINISTIC READS SQL DATA
BEGIN
    DECLARE v_precio DECIMAL(12,2);
    DECLARE v_sup    INT;
    SELECT precio, superficie_m2 INTO v_precio, v_sup
    FROM inmueble WHERE id_inmueble = p_id;
    IF v_sup = 0 THEN RETURN 0; END IF;
    RETURN ROUND(v_precio / v_sup, 2);
END //

CREATE FUNCTION inmuebles_activos(p_id_usuario INT)
RETURNS INT
DETERMINISTIC READS SQL DATA
BEGIN
    DECLARE total INT;
    SELECT COUNT(*) INTO total FROM inmueble
    WHERE id_usuario = p_id_usuario AND estado = 'disponible';
    RETURN total;
END //

-- ── Procedimientos ────────────────────────────────────────────

CREATE PROCEDURE publicar_inmueble(
    IN p_titulo VARCHAR(255), IN p_descripcion TEXT,
    IN p_precio DECIMAL(12,2), IN p_superficie INT,
    IN p_habitaciones INT, IN p_banos INT,
    IN p_garaje TINYINT, IN p_piscina TINYINT, IN p_ascensor TINYINT,
    IN p_id_usuario INT, IN p_id_municipio INT,
    IN p_id_tipo INT, IN p_id_operacion INT, IN p_imagen_url VARCHAR(500)
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
    START TRANSACTION;
    INSERT INTO inmueble (titulo,descripcion,precio,superficie_m2,habitaciones,banos,
                          garaje,piscina,ascensor,estado,id_usuario,id_municipio,id_tipo,id_operacion)
    VALUES (p_titulo,p_descripcion,p_precio,p_superficie,p_habitaciones,p_banos,
            p_garaje,p_piscina,p_ascensor,'disponible',p_id_usuario,p_id_municipio,p_id_tipo,p_id_operacion);
    INSERT INTO imagen (url, es_principal, orden, id_inmueble) VALUES (p_imagen_url, 1, 1, LAST_INSERT_ID());
    COMMIT;
END //

CREATE PROCEDURE cambiar_estado_inmueble(IN p_id INT, IN p_estado VARCHAR(20))
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
    START TRANSACTION;
    SAVEPOINT antes_cambio;
    UPDATE inmueble SET estado = p_estado WHERE id_inmueble = p_id;
    IF p_estado IN ('vendido','alquilado') THEN
        DELETE FROM favorito WHERE id_inmueble = p_id;
    END IF;
    COMMIT;
END //

DELIMITER ;
