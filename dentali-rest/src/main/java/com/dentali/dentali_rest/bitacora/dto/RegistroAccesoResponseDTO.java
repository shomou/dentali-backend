package com.dentali.dentali_rest.bitacora.dto;

import java.time.OffsetDateTime;

import com.dentali.dentali_rest.bitacora.AccionBitacora;
import com.dentali.dentali_rest.bitacora.RecursoBitacora;

public record RegistroAccesoResponseDTO(
        Long id,
        OffsetDateTime fecha,
        String username,
        AccionBitacora accion,
        RecursoBitacora recurso,
        Long recursoId,
        Long pacienteId,
        String ip
) {

}
