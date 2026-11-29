-- ============================================================
-- V11: Usuarios del sistema y sus roles (Fase 4 - Seguridad).
-- Sin INSERT: el primer admin se crea al arrancar, desde variables
-- de entorno. Nunca contraseñas (ni sus hashes) en una migración.
-- ============================================================

-- 1. Usuarios
CREATE TABLE usuarios (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username             VARCHAR(50) NOT NULL
        CONSTRAINT uq_usuarios_username UNIQUE
        CONSTRAINT chk_usuarios_username_formato CHECK (username ~ '^[a-z0-9._-]{3,50}$'),
    password_hash        VARCHAR(100) NOT NULL,
    estado               VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
        CONSTRAINT chk_usuarios_estado CHECK (estado IN ('ACTIVO', 'DESACTIVADO')),
    doctor_id            BIGINT
        CONSTRAINT uq_usuarios_doctor UNIQUE
        CONSTRAINT fk_usuarios_doctor REFERENCES doctores (id),
    fecha_creacion       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    fecha_actualizacion  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Roles (composición: un rol no existe sin su usuario → CASCADE)
CREATE TABLE usuario_roles (
    usuario_id  BIGINT NOT NULL,
    rol         VARCHAR(20) NOT NULL,

    CONSTRAINT pk_usuario_roles PRIMARY KEY (usuario_id, rol),

    CONSTRAINT fk_usuario_roles_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id)
        ON DELETE CASCADE,

    CONSTRAINT chk_usuario_roles_rol CHECK (rol IN ('ADMIN', 'DOCTOR', 'RECEPCION'))
);