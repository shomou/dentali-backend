package com.dentali.dentali_rest.estudios.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record EstudioImagenRequestDTO(
    @NotNull Long doctorId,
    @NotNull Short tipoEstudioId,
    @NotNull @PastOrPresent LocalDate fechaEstudio,
    Long consultaId,
    String descripcion,
    String interpretacion
) {

}
