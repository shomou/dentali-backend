package com.dentali.dentali_rest.pacientes.mapper;

import java.time.LocalDate;
import java.time.Period;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.dentali.dentali_rest.pacientes.Paciente;
import com.dentali.dentali_rest.pacientes.dto.PacienteAdministrativoDTO;
import com.dentali.dentali_rest.pacientes.dto.PacienteRequestDTO;
import com.dentali.dentali_rest.pacientes.dto.PacienteResponseDTO;
import com.dentali.dentali_rest.pacientes.dto.PacienteResumenDTO;

@Mapper (
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PacienteMapper {

    @Mapping(target = "id",ignore = true)
    @Mapping(target = "entidadNacimiento",ignore = true)
    @Mapping(target = "fotoRuta",ignore = true)
    @Mapping(target = "estado",ignore = true)
    @Mapping(target = "fechaCreacion",ignore = true)
    @Mapping(target = "fechaActualizacion",ignore = true)
    @Mapping(target = "estadoCivil", ignore = true)
    @Mapping(target = "domicilioEntidad", ignore = true)
    Paciente toEntity(PacienteRequestDTO dto);

    @InheritConfiguration (name = "toEntity")
    void actualizarEntidad(PacienteRequestDTO dto, @MappingTarget Paciente paciente);

    @Mapping(target = "edad", source = "fechaNacimiento", qualifiedByName = "calcularEdad")
    @Mapping(target = "fotoUrl",
             expression = "java(paciente.getFotoRuta() != null ? \"/api/pacientes/\" + paciente.getId() + \"/foto\" : null)")
    PacienteResponseDTO toResponse(Paciente paciente);
    
    @Mapping(target = "nombreCompleto", source = "paciente", qualifiedByName = "nombrePaciente")
    PacienteResumenDTO toResumen(Paciente paciente);

    @Mapping(target = "edad", source = "fechaNacimiento", qualifiedByName = "calcularEdad")
    @Mapping(target = "fotoUrl",
             expression = "java(paciente.getFotoRuta() != null ? \"/api/pacientes/\" + paciente.getId() + \"/foto\" : null)")
    PacienteAdministrativoDTO toAdministrativo(Paciente paciente);

    @Named("calcularEdad")
    default Integer calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return null;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    @Named("nombrePaciente")
    default String nombrePaciente(Paciente p) {
        return unirNombre(p.getNombre(), p.getPrimerApellido(), p.getSegundoApellido());
    }


    private static String unirNombre(String... partes) {
    return Stream.of(partes)
            .filter(s -> s != null && !s.isBlank())
            .collect(Collectors.joining(" "));
    }
}
