package com.dentali.dentali_rest.seguridad.dto;

import java.util.Set;

public record UsuarioActualDTO(Long id, String username, Long doctorId, Set<String> roles) {

}
