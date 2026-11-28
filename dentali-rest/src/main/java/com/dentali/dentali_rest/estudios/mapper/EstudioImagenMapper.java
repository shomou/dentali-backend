package com.dentali.dentali_rest.estudios.mapper;

import org.mapstruct.Named;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.estudios.EstudioImagen;
import com.dentali.dentali_rest.estudios.dto.EstudioImagenResponseDTO;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EstudioImagenMapper {

    @Mapping (target = "historiaClinicaId", source = "historiaClinica.id")
    @Mapping (target = "consultaId", source = "consulta.id")
    @Mapping (target = "doctorId", source = "doctor.id")
    @Mapping (target = "doctorNombre", source = "doctor", qualifiedByName = "nombreCompleto")
    @Mapping (target = "archivoUrl", source = "id", qualifiedByName = "urlArchivo" )
    EstudioImagenResponseDTO toResponse(EstudioImagen estudio);

    @Named ("nombreCompleto")
    default String nombreCompleto(Doctor doctor){
        if(doctor == null){
            return null;
        }
        return Stream.of(doctor.getNombre(), doctor.getPrimerApellido(), doctor.getSegundoApellido())
                .filter(Objects::nonNull)
                .collect(Collectors.joining());
    }

    @Named("urlArchivo")
    default String urlArchivo(Long id) {
        return "/api/estudios/" + id + "/archivo";
    }
}
