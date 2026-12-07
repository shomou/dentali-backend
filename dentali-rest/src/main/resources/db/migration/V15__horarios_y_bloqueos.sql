-- Rango de horas del día (PostgreSQL no lo trae)
CREATE TYPE timerange AS RANGE (subtype = time);

-- Patrón semanal de cada doctor. Varias filas por día = turnos (el hueco es la comida).
-- Día sin filas = el doctor no trabaja ese día.
CREATE TABLE horarios_doctor (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    doctor_id   BIGINT   NOT NULL REFERENCES doctores (id),
    dia_semana  SMALLINT NOT NULL,   -- 1 = lunes … 7 = domingo (ISO, = DayOfWeek.getValue())
    apertura    TIME     NOT NULL,
    cierre      TIME     NOT NULL,
    CONSTRAINT chk_horarios_dia    CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_horarios_rango  CHECK (cierre > apertura),
    CONSTRAINT ex_horarios_sin_empalme EXCLUDE USING gist (
        doctor_id  WITH =,
        dia_semana WITH =,
        timerange(apertura, cierre, '[)') WITH &&
    )
);

-- Excepciones con fecha: festivos, vacaciones, congreso, comida movida.
-- doctor_id NULL = aplica a todo el consultorio.
CREATE TABLE bloqueos_agenda (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    doctor_id      BIGINT REFERENCES doctores (id),
    inicio         TIMESTAMPTZ  NOT NULL,
    fin            TIMESTAMPTZ  NOT NULL,
    motivo         VARCHAR(100) NOT NULL,
    creado_por_id  BIGINT NOT NULL REFERENCES usuarios (id),
    fecha_creacion TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_bloqueos_rango  CHECK (fin > inicio),
    CONSTRAINT chk_bloqueos_motivo CHECK (btrim(motivo) <> '')
);

CREATE INDEX ix_bloqueos_doctor_inicio ON bloqueos_agenda (doctor_id, inicio);






