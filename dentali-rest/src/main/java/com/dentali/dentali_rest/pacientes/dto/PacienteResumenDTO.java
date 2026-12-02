package com.dentali.dentali_rest.pacientes.dto;

import java.time.LocalDate;

import com.dentali.dentali_rest.pacientes.EstadoPaciente;
import com.dentali.dentali_rest.pacientes.Sexo;

public record PacienteResumenDTO(
    Long id,
    String nombreCompleto,
    LocalDate fechaNacimiento,
    Sexo sexo,
    String telefono,
    EstadoPaciente estado
) {

}
