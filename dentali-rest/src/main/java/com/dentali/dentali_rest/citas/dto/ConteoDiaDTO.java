package com.dentali.dentali_rest.citas.dto;

import java.time.LocalDate;

/** Resumen de un día en la agenda del doctor (fecha en la zona del consultorio). */
public record ConteoDiaDTO(
    LocalDate fecha,
    long pendientes,
    long atendidas,
    long noAsistio
) {

}
