package com.dentali.dentali_rest.citas.dto;

import java.util.List;

public record HorarioResponseDTO(
    Long doctorId, 
    List<TurnoDTO> turnos
) {

}
