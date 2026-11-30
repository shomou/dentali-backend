package com.dentali.dentali_rest.seguridad.dto;

import java.time.OffsetDateTime;
import java.util.Set;

public record UsuarioResponseDTO(
    Long id,
    String username,
    String estado,
    Long doctorId,
    Set<String> roles,
    OffsetDateTime fechaCreacion
) {}
