-- ============================================================
-- V14: Enlace consulta → cita. Opcional (urgencias sin cita) y único
-- (una cita produce como máximo UNA consulta).
-- ============================================================

ALTER TABLE consultas
    ADD COLUMN cita_id BIGINT REFERENCES citas (id);

ALTER TABLE consultas
    ADD CONSTRAINT uq_consultas_cita UNIQUE (cita_id);