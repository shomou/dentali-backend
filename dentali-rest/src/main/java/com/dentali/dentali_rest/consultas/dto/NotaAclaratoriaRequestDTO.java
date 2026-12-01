package com.dentali.dentali_rest.consultas.dto;

import jakarta.validation.constraints.NotBlank;


public record NotaAclaratoriaRequestDTO(
    
    @NotBlank  String texto
) {

}
