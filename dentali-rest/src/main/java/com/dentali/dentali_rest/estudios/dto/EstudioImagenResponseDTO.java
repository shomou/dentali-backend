package com.dentali.dentali_rest.estudios.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.dentali.dentali_rest.catalogos.dto.CatalogoResponseDTO;

public record EstudioImagenResponseDTO(
    Long id,
    Long historiaClinicaId,
    Long consultaId,
    Long doctorId,
    String doctorNombre,
    CatalogoResponseDTO tipoEstudio,
    LocalDate fechaEstudio,
    String descripcion,
    String interpretacion,
    String nombreOriginal,
    String tipoContenido,
    Long tamanoBytes,
    String archivoUrl,                       // "/api/estudios/5/archivo", NUNCA la ruta en disco
    OffsetDateTime fechaCreacion
) {

}
