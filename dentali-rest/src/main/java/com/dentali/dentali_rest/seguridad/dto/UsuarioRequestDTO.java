package com.dentali.dentali_rest.seguridad.dto;

import java.util.Set;

import com.dentali.dentali_rest.seguridad.Rol;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
    @NotBlank @Size(min = 3, max = 50) String username,
    @NotBlank @Size(min = 12, max = 72, message = "La contraseña debe tener entre 12 y 72 caracteres") String password,
    @NotEmpty Set<Rol> roles,
    Long doctorId
) {}
