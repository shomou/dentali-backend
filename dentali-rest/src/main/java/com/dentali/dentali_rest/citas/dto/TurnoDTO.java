package com.dentali.dentali_rest.citas.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record TurnoDTO(

    @NotNull(message = "El día es obligatorio") DayOfWeek dia, 
    @NotNull(message = "La apertura es obligatoria") LocalTime apertura,
    @NotNull(message = "El cierre es obligatorio") LocalTime cierre

) {

    @JsonIgnore
    @AssertTrue(message = "El cierre debe ser posterior a la apertura")
    public boolean isRangoValido() {
        return apertura == null || cierre == null || cierre.isAfter(apertura);
    }

}
