package com.dentali.dentali_rest.citas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.dentali.dentali_rest.citas.Cita;
import com.dentali.dentali_rest.citas.dto.CitaResponseDTO;
import com.dentali.dentali_rest.doctores.mapper.NombreDoctor;
import com.dentali.dentali_rest.pacientes.mapper.NombrePaciente;

@Mapper (
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR,
    uses = {NombreDoctor.class, NombrePaciente.class}
)
public interface CitaMapper {

    @Mapping(target = "pacienteId", source = "paciente.id")
    @Mapping(target = "pacienteNombre", source = "paciente", qualifiedByName = "nombrePaciente")
    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorNombre", source = "doctor", qualifiedByName = "nombreCompleto")
    @Mapping(target = "creadaPor", source = "creadaPor.username")
    CitaResponseDTO toResponse(Cita cita);

}
