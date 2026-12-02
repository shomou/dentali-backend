package com.dentali.dentali_rest.estudios.mapper;

import org.mapstruct.Named;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;


import com.dentali.dentali_rest.doctores.mapper.NombreDoctor;
import com.dentali.dentali_rest.estudios.EstudioImagen;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenResponseDTO;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = NombreDoctor.class)
public interface EstudioImagenMapper {

    @Mapping (target = "historiaClinicaId", source = "historiaClinica.id")
    @Mapping (target = "consultaId", source = "consulta.id")
    @Mapping (target = "doctorId", source = "doctor.id")
    @Mapping (target = "doctorNombre", source = "doctor", qualifiedByName = "nombreCompleto")
    @Mapping (target = "archivoUrl", source = "id", qualifiedByName = "urlArchivo" )
    EstudioImagenResponseDTO toResponse(EstudioImagen estudio);

    

    @Named("urlArchivo")
    default String urlArchivo(Long id) {
        return "/api/estudios/" + id + "/archivo";
    }
}
