
CREATE TABLE citas(

    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    paciente_id BIGINT NOT NULL REFERENCES pacientes (id),
    doctor_id BIGINT NOT NULL REFERENCES doctores (id),
    inicio TIMESTAMPTZ NOT NULL,
    fin TIMESTAMPTZ NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADA',
    notas TEXT,
    creada_por_id BIGINT NOT NULL REFERENCES usuarios (id),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_actualizacion TIMESTAMPTZ,
    CONSTRAINT ck_citas_estado CHECK (estado IN ('PROGRAMADA', 'CONFIRMADA', 'ATENDIDA', 'CANCELADA', 'NO_ASISTIO')),
    CONSTRAINT ck_citas_rango CHECK (fin > inicio)
);

CREATE INDEX ix_citas_paciente_fecha ON citas (paciente_id, inicio);

CREATE EXTENSION IF NOT EXISTS btree_gist;

-- Un doctor no puede tener dos citas que se traslapen ('[)': 10:00–10:30 y 10:30–11:00 sí caben)
ALTER TABLE citas ADD CONSTRAINT ex_citas_doctor_sin_empalme
    EXCLUDE USING gist(
        doctor_id WITH =,
        tstzrange(inicio, fin, '[)') WITH &&
    )
    WHERE (estado <> 'CANCELADA');

-- Un paciente tampoco, aunque sea con doctores distintos
ALTER TABLE citas ADD CONSTRAINT ex_citas_paciente_sin_empalme
    EXCLUDE USING gist(
        paciente_id WITH =,
        tstzrange(inicio, fin, '[)') WITH &&
    )
    WHERE (estado <> 'CANCELADA');