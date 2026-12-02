package com.dentali.dentali_rest.doctores.mapper;


import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.mapstruct.Named;

import com.dentali.dentali_rest.doctores.Doctor;

public final class NombreDoctor {
    private NombreDoctor() {
    }

    @Named("nombreCompleto")
    public static String nombreCompleto(Doctor doctor){
        if(doctor == null){
            return null;
        }
        return Stream.of(doctor.getNombre(), doctor.getPrimerApellido(), doctor.getSegundoApellido())
                 .filter(s -> s != null && !s.isBlank())   // descarta null y ""
            .collect(Collectors.joining(" "));        // une con un espacio
    }
}
