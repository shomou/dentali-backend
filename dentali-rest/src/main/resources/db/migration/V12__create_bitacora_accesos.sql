-- ============================================================
-- V12: Bitácora de accesos al expediente (NOM-024, LFPDPPP)
-- Registra QUIÉN hizo QUÉ, CUÁNDO, sobre QUÉ registro y de QUÉ paciente.
-- NO guarda el contenido clínico: solo el hecho del acceso.
-- Solo admite INSERT: ni UPDATE, ni DELETE, ni TRUNCATE.
-- ============================================================

CREATE TABLE bitacora_accesos (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- La pone la BD: Java no puede mandar una fecha falsa
    fecha        TIMESTAMPTZ  NOT NULL DEFAULT now(),

    usuario_id   BIGINT       NOT NULL REFERENCES usuarios (id),
    username     VARCHAR(50)  NOT NULL,   -- copia legible: se lee sin JOIN

    accion       VARCHAR(20)  NOT NULL,
    recurso      VARCHAR(30)  NOT NULL,
    recurso_id   BIGINT,                  -- NULL p. ej. en un listado

    paciente_id  BIGINT       NOT NULL REFERENCES pacientes (id),

    ip           VARCHAR(45),             -- 45 = IPv6 más larga en texto

    CONSTRAINT ck_bitacora_accion CHECK (accion IN
        ('CONSULTAR', 'CREAR', 'MODIFICAR', 'FIRMAR', 'ELIMINAR', 'DESCARGAR')),

    CONSTRAINT ck_bitacora_recurso CHECK (recurso IN
        ('PACIENTE', 'HISTORIA_CLINICA', 'CONSULTA', 'NOTA_ACLARATORIA', 'ESTUDIO_IMAGEN'))
);

COMMENT ON TABLE bitacora_accesos IS
    'Bitácora append-only de accesos al expediente clínico (NOM-024). No editable.';

-- ------------------------------------------------------------
-- Índices: la tabla SOLO crece, sin índices cada búsqueda la recorre entera
-- ------------------------------------------------------------
-- "¿Quién vio el expediente de este paciente?" (lo que pregunta la doctora)
CREATE INDEX ix_bitacora_paciente_fecha ON bitacora_accesos (paciente_id, fecha DESC);

-- "¿Qué ha consultado este usuario?" (lo que revisa el ADMIN)
CREATE INDEX ix_bitacora_usuario_fecha  ON bitacora_accesos (usuario_id, fecha DESC);

-- ------------------------------------------------------------
-- Protección: una bitácora editable no sirve como evidencia
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_bitacora_solo_insertar()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    -- TG_OP = 'UPDATE', 'DELETE' o 'TRUNCATE' según qué disparó el trigger
    RAISE EXCEPTION 'La bitácora de accesos no se puede modificar ni borrar (operación % rechazada)', TG_OP;
    -- P0001 por defecto → tu GlobalExceptionHandler lo traduce a 409
END;
$$;

-- Fila por fila: cubre UPDATE y DELETE
CREATE TRIGGER tr_bitacora_sin_cambios
    BEFORE UPDATE OR DELETE ON bitacora_accesos
    FOR EACH ROW
    EXECUTE FUNCTION fn_bitacora_solo_insertar();

-- TRUNCATE vacía la tabla SIN disparar los triggers de DELETE → necesita el suyo.
-- Solo existe a nivel sentencia (no hay "filas" en un TRUNCATE).
CREATE TRIGGER tr_bitacora_sin_truncate
    BEFORE TRUNCATE ON bitacora_accesos
    FOR EACH STATEMENT
    EXECUTE FUNCTION fn_bitacora_solo_insertar();