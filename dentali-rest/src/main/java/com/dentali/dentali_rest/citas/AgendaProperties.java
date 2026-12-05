package com.dentali.dentali_rest.citas;

import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dentali.agenda")
public record AgendaProperties(int duracionMinutos, ZoneId zonaHoraria) {

	public AgendaProperties {
		if (duracionMinutos <= 0) {
			throw new IllegalStateException(
					"dentali.agenda.duracion-minutos debe ser mayor que 0 (vale " + duracionMinutos + ")");
		}
		if (zonaHoraria == null) {
			throw new IllegalStateException("Falta dentali.agenda.zona-horaria (por ejemplo America/Mexico_City)");
		}

	}

}
