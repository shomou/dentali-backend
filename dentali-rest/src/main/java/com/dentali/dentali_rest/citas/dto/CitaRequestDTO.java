package com.dentali.dentali_rest.citas.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lo que manda recepción al agendar. Sin estado (nace PROGRAMADA) ni el creadaPor (sale de la sessión) */
public record CitaRequestDTO(
    @NotNull Long pacienteId,
    @NotNull Long doctorId,
    @NotNull OffsetDateTime inicio,
    OffsetDateTime fin,
    @NotBlank @Size (max = 200) String motivo,
    String notas
) {

}
