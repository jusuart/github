-- =====================================================================
-- monster_days - Módulo cuentas con login y ranking
-- Ejecutar DESPUÉS de modulo_jugadores/sql/monster_days_bd.sql
-- Uso: mysql -u root -p < sql/cuentas_ranking.sql
-- (El ALTER TABLE se ejecuta una sola vez por cada creación de la base.)
-- =====================================================================
USE monster_days_bd;

DROP TABLE IF EXISTS puntaje;

-- Credenciales del jugador: nunca se guarda la contraseña, solo su hash
-- PBKDF2-HMAC-SHA256 (64 caracteres hex) y la sal aleatoria (32 hex).
-- Quedan NULL para los jugadores de ejemplo, que no pueden iniciar sesión
-- hasta registrarse con contraseña.
ALTER TABLE jugador
  ADD COLUMN clave_hash VARCHAR(64) NULL,
  ADD COLUMN sal        VARCHAR(32) NULL;

-- Puntajes (partidas ganadas) que alimentan el ranking por mapa,
-- misión y dificultad. El tiempo menor es mejor.
CREATE TABLE puntaje (
  id_puntaje      INT         NOT NULL AUTO_INCREMENT,
  id_jugador      INT         NOT NULL,
  mapa            VARCHAR(10) NOT NULL,   -- 'base' | 'infernal'
  nivel           TINYINT     NOT NULL,   -- misión 1..4
  dificultad      VARCHAR(10) NOT NULL,   -- facil | normal | dificil
  tiempo_segundos INT         NOT NULL,   -- duración de la partida
  estrellas       TINYINT     NOT NULL,   -- 1..3
  fecha_registro  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_puntaje),
  KEY ix_puntaje_ranking (mapa, nivel, dificultad, tiempo_segundos),
  CONSTRAINT fk_puntaje_jugador FOREIGN KEY (id_jugador)
    REFERENCES jugador (id_jugador) ON DELETE CASCADE,
  CONSTRAINT ck_puntaje_mapa       CHECK (mapa IN ('base', 'infernal')),
  CONSTRAINT ck_puntaje_nivel      CHECK (nivel BETWEEN 1 AND 4),
  CONSTRAINT ck_puntaje_dificultad CHECK (dificultad IN ('facil', 'normal', 'dificil')),
  CONSTRAINT ck_puntaje_tiempo     CHECK (tiempo_segundos BETWEEN 1 AND 7200),
  CONSTRAINT ck_puntaje_estrellas  CHECK (estrellas BETWEEN 1 AND 3)
) ENGINE=InnoDB;

-- Datos de ejemplo (jugadores 1 y 2 vienen del script base)
INSERT INTO puntaje (id_jugador, mapa, nivel, dificultad, tiempo_segundos, estrellas) VALUES
  (1, 'base', 1, 'normal', 185, 3),
  (1, 'base', 1, 'normal', 172, 3),
  (2, 'base', 1, 'normal', 201, 2),
  (2, 'infernal', 1, 'dificil', 340, 1),
  (1, 'base', 2, 'facil', 410, 2);
