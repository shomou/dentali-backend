
package com.dentali.dentali_rest.citas;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum EstadoCita {
    PROGRAMADA, CONFIRMADA, ATENDIDA, CANCELADA, NO_ASISTIO;
    
    private static final Map<EstadoCita, Set<EstadoCita>> SIGUIENTES = Map.of(
        PROGRAMADA, EnumSet.of(CONFIRMADA, ATENDIDA, CANCELADA, NO_ASISTIO),
        CONFIRMADA, EnumSet.of(PROGRAMADA, ATENDIDA, CANCELADA, NO_ASISTIO),
        ATENDIDA, EnumSet.noneOf(EstadoCita.class),
        CANCELADA, EnumSet.noneOf(EstadoCita.class),
        NO_ASISTIO, EnumSet.noneOf(EstadoCita.class)
    );

    public boolean puedePasarA(EstadoCita destino){
        return SIGUIENTES.get(this).contains(destino);
    }

    public boolean esFinal() {
        return SIGUIENTES.get(this).isEmpty();
    }
}
