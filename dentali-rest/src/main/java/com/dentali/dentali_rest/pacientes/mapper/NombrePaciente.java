package com.dentali.dentali_rest.pacientes.mapper;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.mapstruct.Named;

import com.dentali.dentali_rest.pacientes.Paciente;

public final class NombrePaciente {

    private NombrePaciente(){}

    @Named("nombrePaciente")
    public static String nombrePaciente(Paciente paciente){
        if(paciente == null){
            return null;
        }

        return Stream.of(paciente.getNombre(), paciente.getPrimerApellido(), paciente.getSegundoApellido())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }

}
