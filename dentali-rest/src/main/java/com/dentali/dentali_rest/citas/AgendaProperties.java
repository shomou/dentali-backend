package com.dentali.dentali_rest.citas;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties (prefix = "dentali.agenda")
public record AgendaProperties(int duracionMinutos) {

    public AgendaProperties{
        if(duracionMinutos <= 0){
            throw new IllegalStateException(
                  "dentali.agenda.duracion-minutos debe ser mayor que 0 (vale " + duracionMinutos + ")"
            );
        }

    }

}
