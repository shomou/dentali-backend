package com.dentali.dentali_rest.citas.dto;

import java.time.OffsetDateTime;

import com.dentali.dentali_rest.citas.EstadoCita;

public record CitaResponseDTO(
    Long id,
    Long pacienteId,
    String pacienteNombre,
    Long doctorId,
    String doctorNombre,
    OffsetDateTime inicio,
    OffsetDateTime fin,
    String motivo,
    EstadoCita estado,
    String notas,
    String creadaPor,
    OffsetDateTime fechaCreacion
) {

}
