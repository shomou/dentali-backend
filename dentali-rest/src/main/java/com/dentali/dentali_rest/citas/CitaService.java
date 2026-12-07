package com.dentali.dentali_rest.citas;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentali.dentali_rest.citas.dto.CitaRequestDTO;
import com.dentali.dentali_rest.citas.dto.CitaResponseDTO;
import com.dentali.dentali_rest.citas.dto.ConteoDiaDTO;
import com.dentali.dentali_rest.citas.dto.ReagendarCitaDTO;
import com.dentali.dentali_rest.citas.mapper.CitaMapper;
import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.doctores.DoctorRepository;
import com.dentali.dentali_rest.doctores.EstadoDoctor;
import com.dentali.dentali_rest.doctores.mapper.NombreDoctor;
import com.dentali.dentali_rest.pacientes.EstadoPaciente;
import com.dentali.dentali_rest.pacientes.Paciente;
import com.dentali.dentali_rest.pacientes.PacienteRepository;
import com.dentali.dentali_rest.pacientes.mapper.NombrePaciente;
import com.dentali.dentali_rest.seguridad.Usuario;
import com.dentali.dentali_rest.seguridad.UsuarioActual;
import com.dentali.dentali_rest.seguridad.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CitaService {

	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	/** Loque ve el doctor en su agenda: todo menos las anceladas */
	private static final Set<EstadoCita> VISIBLES_PARA_DOCTOR = EnumSet.of(
			EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA, EstadoCita.ATENDIDA, EstadoCita.NO_ASISTIO);

	/** Rango máximo que se puede pedir de una vez: unos dos meses */
	private static final long MAX_DIAS_RANGO = 62;

	private final CitaRepository citaRepository;
	private final PacienteRepository pacienteRepository;
	private final DoctorRepository doctorRepository;
	private final UsuarioRepository usuarioRepository;
	private final UsuarioActual usuarioActual;
	private final CitaMapper citaMapper;
	private final AgendaProperties agenda;
	private final HorarioDoctorRepository horarioRepository;
	private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");
	private static final Locale ES_MX = Locale.forLanguageTag("es-MX");

	// ------------------------- Consultas ---------------------------
	public CitaResponseDTO obtener(Long id) {
		return citaMapper.toResponse(buscarCita(id));
	}

	public Page<CitaResponseDTO> buscar(OffsetDateTime desde, OffsetDateTime hasta, Long doctorId, EstadoCita estado,
			Pageable pageable) {
		validarRango(desde, hasta);
		return citaRepository.buscar(desde, hasta, doctorId, estado, pageable).map(citaMapper::toResponse);
	}

	/**
	 * Las citas del doctor que inicio sesión. Nunca recibe doctorId: sale de la
	 * sesión.
	 */
	public List<CitaResponseDTO> miAgenda(OffsetDateTime desde, OffsetDateTime hasta) {
		return citasDelDoctorActual(desde, hasta).stream()
				.map(citaMapper::toResponse)
				.toList();
	}

	/**
	 * Cuantas citas tiene por día (fecha en la zona del consultorio), ordenado por
	 * fecha.
	 */
	public List<ConteoDiaDTO> miConteo(OffsetDateTime desde, OffsetDateTime hasta) {
		Map<LocalDate, List<Cita>> porDia = citasDelDoctorActual(desde, hasta).stream()
				.collect(Collectors.groupingBy(
						c -> c.getInicio().atZoneSameInstant(agenda.zonaHoraria()).toLocalDate(),
						TreeMap::new,
						Collectors.toList()));

		return porDia.entrySet().stream()
				.map(e -> new ConteoDiaDTO(
						e.getKey(),
						contar(e.getValue(), EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA),
						contar(e.getValue(), EstadoCita.ATENDIDA),
						contar(e.getValue(), EstadoCita.NO_ASISTIO)))
				.toList();
	}

	// ------------------ Escrituras ------------------

	@Transactional
	public CitaResponseDTO crear(CitaRequestDTO dto) {
		Paciente paciente = pacienteActivo(dto.pacienteId());
		Doctor doctor = doctorActivo(dto.doctorId());
		OffsetDateTime fin = calcularFin(dto.inicio(), dto.fin());
		validarHorarioDeCita(doctor, paciente, dto.inicio(), fin, null);

		Usuario creador = usuarioRepository.getReferenceById(usuarioActual.obtener().id());
		Cita cita = new Cita(paciente, doctor, dto.inicio(), fin, dto.motivo().strip(), creador);
		cita.setNotas(limpiar(dto.notas()));

		return citaMapper.toResponse(citaRepository.save(cita));
	}

	@Transactional
	public CitaResponseDTO reagendar(Long id, ReagendarCitaDTO dto) {
		Cita cita = buscarCita(id);
		OffsetDateTime fin = calcularFin(dto.inicio(), dto.fin());
		validarHorarioDeCita(cita.getDoctor(), cita.getPaciente(), dto.inicio(), fin, cita.getId());

		cita.reagendar(dto.inicio(), fin);
		citaRepository.flush(); // si la BD detecta un empalme de último segundo, falla AQUÍ
		return citaMapper.toResponse(cita);
	}

	@Transactional
	public CitaResponseDTO confirmar(Long id) {
		Cita cita = buscarCita(id);
		cita.confirmar();
		return citaMapper.toResponse(cita);
	}

	@Transactional
	public CitaResponseDTO cancelar(Long id) {
		Cita cita = buscarCita(id);
		cita.cancelar();
		return citaMapper.toResponse(cita);
	}

	@Transactional
	public CitaResponseDTO marcarNoAsistio(Long id) {
		Cita cita = buscarCita(id);
		if (cita.getInicio().isAfter(OffsetDateTime.now())) {
			throw new ReglaNegocioException(
					"Todavía no llega la hora de la cita; no se puede marcar como no asistida.");
		}
		cita.marcarNoAsistio();
		return citaMapper.toResponse(cita);
	}

	// ------------------------- Ayudantes ---------------------------
	private Cita buscarCita(Long id) {
		return citaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cita", id));
	}

	private Paciente pacienteActivo(Long id) {
		Paciente paciente = pacienteRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Paciente", id));
		if (paciente.getEstado() != EstadoPaciente.ACTIVO) {
			throw new ReglaNegocioException("El paciente " + id + " está desactivado; no se le pueden agendar citas.");
		}
		return paciente;
	}

	private Doctor doctorActivo(Long id) {
		Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Doctor", id));
		if (doctor.getEstado() != EstadoDoctor.ACTIVO) {
			throw new ReglaNegocioException("El doctor " + id + " está desactivado; no se le pueden agendar citas.");
		}
		return doctor;
	}

	private OffsetDateTime calcularFin(OffsetDateTime inicio, OffsetDateTime fin) {
		return (fin != null) ? fin : inicio.plusMinutes(agenda.duracionMinutos());
	}

	private void verificarFuturo(OffsetDateTime inicio) {
		if (!inicio.isAfter(OffsetDateTime.now())) {
			throw new ReglaNegocioException("No se pueden agendar citas en el pasado.");
		}
	}

	private void verificarSinEmpalmes(Doctor doctor, Paciente paciente, OffsetDateTime inicio, OffsetDateTime fin,
			Long excluirId) {
		List<Cita> delDoctor = citaRepository.empalmesDelDoctor(doctor.getId(), inicio, fin, excluirId,
				EstadoCita.CANCELADA);
		if (!delDoctor.isEmpty()) {
			Cita otra = delDoctor.get(0);
			throw new ReglaNegocioException("El Dr(a). " + NombreDoctor.nombreCompleto(doctor)
					+ " ya tiene una cita de " + hora(otra.getInicio()) + " a " + hora(otra.getFin()) + ".");
		}
		List<Cita> delPaciente = citaRepository.empalmesDelPaciente(paciente.getId(), inicio, fin, excluirId,
				EstadoCita.CANCELADA);
		if (!delPaciente.isEmpty()) {
			Cita otra = delPaciente.get(0);
			throw new ReglaNegocioException(NombrePaciente.nombrePaciente(paciente) + " ya tiene una cita de "
					+ hora(otra.getInicio()) + " a " + hora(otra.getFin()) + ".");
		}
	}

	/** La BD guarda en UTC: se muestra en la zona del consultorio. */
	private String hora(OffsetDateTime instante) {
		return instante.atZoneSameInstant(agenda.zonaHoraria()).format(HORA);
	}

	private String limpiar(String texto) {
		return (texto == null || texto.isBlank()) ? null : texto.strip();
	}

	private List<Cita> citasDelDoctorActual(OffsetDateTime desde, OffsetDateTime hasta) {
		validarRango(desde, hasta);
		Doctor doctor = usuarioActual.doctorActivo();
		return citaRepository.agendaDelDoctor(doctor.getId(), desde, hasta, VISIBLES_PARA_DOCTOR);
	}

	private void validarRango(OffsetDateTime desde, OffsetDateTime hasta) {

		if (!hasta.isAfter(desde)) {
			throw new ReglaNegocioException("La fecha 'hasta' debe ser posterior a 'desde'.");
		}
		if (Duration.between(desde, hasta).toDays() > MAX_DIAS_RANGO) {
			throw new ReglaNegocioException("El rango no puede ser mayor a " + MAX_DIAS_RANGO + " días.");
		}
	}

	private static long contar(List<Cita> citas, EstadoCita... estados) {
		Set<EstadoCita> buscados = Set.of(estados);
		return citas.stream().filter(c -> buscados.contains(c.getEstado())).count();
	}

	private void verificarDentroDeHorario(Doctor doctor, OffsetDateTime inicio, OffsetDateTime fin) {
		ZoneId zona = agenda.zonaHoraria();
		LocalDateTime ini = inicio.atZoneSameInstant(zona).toLocalDateTime();
		LocalDateTime fn = fin.atZoneSameInstant(zona).toLocalDateTime();

		if (!fn.toLocalDate().equals(ini.toLocalDate())) {
			throw new ReglaNegocioException("La cita debe empezar y terminar el mismo día.");
		}

		String nombre = NombreDoctor.nombreCompleto(doctor);
		DayOfWeek dia = ini.getDayOfWeek();
		String nombreDia = dia.getDisplayName(TextStyle.FULL, ES_MX);
		List<HorarioDoctor> turnos = horarioRepository.findByDoctorIdAndDiaSemanaOrderByAperturaAsc(doctor.getId(),
				dia);
		if (turnos.isEmpty()) {
			if (!horarioRepository.existsByDoctorId(doctor.getId())) {
				throw new ReglaNegocioException("El Dr(a). " + nombre
						+ " no tiene horario configurado; no se le pueden agendar citas.");
			}
			throw new ReglaNegocioException("El Dr(a). " + nombre + " no atiende ese día (" + nombreDia + ").");
		}

		LocalTime horaInicio = ini.toLocalTime();
		LocalTime horaFin = fn.toLocalTime();
		if (turnos.stream().noneMatch(t -> t.cubre(horaInicio, horaFin))) {
			String horario = turnos.stream()
					.map(t -> t.getApertura().format(HH_MM) + "–" + t.getCierre().format(HH_MM))
					.collect(Collectors.joining(", "));
			throw new ReglaNegocioException("La cita de " + horaInicio.format(HH_MM) + " a " + horaFin.format(HH_MM)
					+ " no cabe en el horario del Dr(a). " + nombre + " el " + nombreDia + ": " + horario + ".");
		}

	}

	private void validarHorarioDeCita(Doctor doctor, Paciente paciente,
                                  OffsetDateTime inicio, OffsetDateTime fin, Long excluirId) {
    	verificarFuturo(inicio);
    	verificarDentroDeHorario(doctor, inicio, fin);
    	verificarSinEmpalmes(doctor, paciente, inicio, fin, excluirId);
	}

}
