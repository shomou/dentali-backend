package com.dentali.dentali_rest.seguridad.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordDTO(
    @NotBlank  String passwordActual,
    @NotBlank  @Size(min = 12, max = 72, message = "La contraseña debe tener entre 12 y 72 caracteres") String passwordNueva
) {

}
