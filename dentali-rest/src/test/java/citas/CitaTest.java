package citas;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import com.dentali.dentali_rest.citas.Cita;
import com.dentali.dentali_rest.citas.EstadoCita;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;

public class CitaTest {

    private static final OffsetDateTime DIEZ = OffsetDateTime.parse("2026-12-10T10:00:00-06:00");

    
    private Cita nueva() {
        // paciente, doctor y usuario no importan para las reglas de estado
        return new Cita(null, null, DIEZ, DIEZ.plusMinutes(30), "revisión", null);
    }

    @Test
    void empiezaProgramada() {
        assertEquals(EstadoCita.PROGRAMADA, nueva().getEstado());
    }

    @Test
    void reagendarUnaConfirmadaLaRegresaAProgramada() {
        Cita cita = nueva();
        cita.confirmar();
        cita.reagendar(DIEZ.plusHours(1), DIEZ.plusHours(1).plusMinutes(30));
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
    }

    @Test
    void unaCanceladaNoSeConfirma() {
        Cita cita = nueva();
        cita.cancelar();
        assertThrows(ReglaNegocioException.class, cita::confirmar);
    }

    @Test
    void unaFinalNoSeReagenda() {
        Cita cita = nueva();
        cita.marcarNoAsistio();
        assertThrows(ReglaNegocioException.class,
                () -> cita.reagendar(DIEZ.plusDays(1), DIEZ.plusDays(1).plusMinutes(30)));
    }

    @Test
    void finAntesDelInicioSeRechaza() {
        assertThrows(ReglaNegocioException.class,
                () -> new Cita(null, null, DIEZ, DIEZ.minusMinutes(5), "revisión", null));
    }

    @Test
    void pendientesSonExactamenteLosEstadosNoFinales(){
         Set<EstadoCita> noFinales = Arrays.stream(EstadoCita.values())
            .filter(estado -> !estado.esFinal())
            .collect(Collectors.toSet());

        assertEquals(noFinales, EstadoCita.PENDIENTES);
    }

}
