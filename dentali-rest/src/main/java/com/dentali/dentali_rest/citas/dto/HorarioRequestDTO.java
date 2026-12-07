package com.dentali.dentali_rest.citas.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record HorarioRequestDTO(
    @NotNull (message = "La lista de turnos es obligatoria")
    List<@NotNull @Valid  TurnoDTO> turnos
) {
}
