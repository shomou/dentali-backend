package com.dentali.dentali_rest.consultas.mapper;

import java.math.BigDecimal;


import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.dentali.dentali_rest.consultas.CalculadoraImc;
import com.dentali.dentali_rest.consultas.Consulta;
import com.dentali.dentali_rest.consultas.NotaAclaratoria;
import com.dentali.dentali_rest.consultas.SignosVitales;
import com.dentali.dentali_rest.consultas.dto.ConsultaRequestDTO;
import com.dentali.dentali_rest.consultas.dto.ConsultaResponseDTO;
import com.dentali.dentali_rest.consultas.dto.NotaAclaratoriaResponseDTO;
import com.dentali.dentali_rest.doctores.mapper.NombreDoctor;

@Mapper (componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = NombreDoctor.class)
public interface ConsultaMapper {

    // ----------- DTO -> Entidad -----------
    @Mapping (target = "id", ignore = true)
    @Mapping (target = "historiaClinica", ignore = true)
    @Mapping (target = "doctor", ignore = true)
    @Mapping (target = "fechaCreacion", ignore = true)
    Consulta toEntity(ConsultaRequestDTO dto);

    @InheritConfiguration (name = "toEntity")
    void actualizarEntidad(ConsultaRequestDTO dto, @MappingTarget Consulta consulta);

    // ---------- Entidad -> DTO -----------
    @Mapping (target = "historiaClinicaId", source = "historiaClinica.id")
    @Mapping (target = "doctorId", source = "doctor.id")
    @Mapping (target = "doctorNombre", source = "doctor", qualifiedByName = "nombreCompleto")
    @Mapping (target = "imc", source = "signosVitales", qualifiedByName = "calcularImc")
    @Mapping (target = "firmada", expression = "java(consulta.estaFirmada())")
    @Mapping (target = "citaId", source = "cita.id")
    ConsultaResponseDTO toResponse(Consulta consulta);

    @Mapping (target = "consultaId", source = "consulta.id")
    @Mapping (target = "doctorId", source = "doctor.id")
    @Mapping (target = "doctorNombre", source = "doctor", qualifiedByName = "nombreCompleto")
    NotaAclaratoriaResponseDTO toResponse (NotaAclaratoria nota);

    // ---------- Ayudantes -----------
    @Named("calcularImc")
    default BigDecimal calcularImc(SignosVitales sv) {
        return sv == null ? null : CalculadoraImc.calcular(sv.getPesoKg(), sv.getTallaM());
    }

}
