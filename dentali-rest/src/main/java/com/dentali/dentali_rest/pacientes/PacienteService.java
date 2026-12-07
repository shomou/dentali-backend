package com.dentali.dentali_rest.pacientes;

import java.time.OffsetDateTime;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.dentali.dentali_rest.catalogos.EntidadFederativa;
import com.dentali.dentali_rest.catalogos.EntidadFederativaRepository;
import com.dentali.dentali_rest.catalogos.EstadoCivil;
import com.dentali.dentali_rest.catalogos.EstadoCivilRepository;
import com.dentali.dentali_rest.citas.CitaRepository;
import com.dentali.dentali_rest.citas.EstadoCita;
import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.common.storage.FileStorageService;
import com.dentali.dentali_rest.pacientes.dto.PacienteDetalleDTO;
import com.dentali.dentali_rest.pacientes.dto.PacienteRequestDTO;
import com.dentali.dentali_rest.pacientes.dto.PacienteResumenDTO;
import com.dentali.dentali_rest.pacientes.mapper.PacienteMapper;
import com.dentali.dentali_rest.seguridad.Rol;
import com.dentali.dentali_rest.seguridad.UsuarioActual;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final EntidadFederativaRepository entidadFederativaRepository;
    private final EstadoCivilRepository estadoCivilRepository;
    private final PacienteMapper pacienteMapper;
    private final FileStorageService fileStorageService;
    private final UsuarioActual usuarioActual;
    private final CitaRepository citaRepository;

    // ------------------ Consultas ---------------------
    public Page<PacienteResumenDTO> buscar(String texto, Pageable pageable) {
        Page<Paciente> pagina = (texto == null || texto.isBlank())
                ? pacienteRepository.findByEstado(EstadoPaciente.ACTIVO, pageable)
                : pacienteRepository.buscar(EstadoPaciente.ACTIVO, texto.trim(), pageable);

        return pagina.map(pacienteMapper::toResumen);
    }

    public PacienteDetalleDTO obtenerPorId(Long id) {
        return aDetalle(buscarPaciente(id));
    }

    // --------------- Escrituras ---------------------

    @Transactional
    public PacienteDetalleDTO crear(PacienteRequestDTO dto) {
        EntidadFederativa entidad = validarYObtenerEntidad(dto, null);

        Paciente paciente = pacienteMapper.toEntity(dto);

        if (!puedeVerDatosSensibles()) {
            paciente.setReligion(null);
        }

        paciente.setEntidadNacimiento(entidad);
        paciente.setEstadoCivil(buscarEstadoCivil(dto.estadoCivilId()));
        paciente.setDomicilioEntidad(buscarEntidadOpcional(dto.domicilioEntidadId()));

        return aDetalle(pacienteRepository.save(paciente));
    }

    @Transactional
    public PacienteDetalleDTO actualizar(Long id, PacienteRequestDTO dto) {
        Paciente paciente = buscarPaciente(id);
        EntidadFederativa entidad = validarYObtenerEntidad(dto, id);

        String religionPrevia = paciente.getReligion();

        pacienteMapper.actualizarEntidad(dto, paciente);

        if(!puedeVerDatosSensibles()){
            paciente.setReligion(religionPrevia);
        }

        paciente.setEntidadNacimiento(entidad);
        paciente.setEstadoCivil(buscarEstadoCivil(dto.estadoCivilId()));
        paciente.setDomicilioEntidad(buscarEntidadOpcional(dto.domicilioEntidadId()));

        return aDetalle(paciente); // dirty checking
    }

    @Transactional
    public void desactivar(Long id) {

        Paciente paciente = buscarPaciente(id);
        long pendientes = citaRepository.countByPacienteIdAndEstadoInAndFinAfter(
            id, EstadoCita.PENDIENTES, OffsetDateTime.now());
        if(pendientes > 0){
            throw new ReglaNegocioException("El paciente con id " + id + " tiene " + pendientes
                + " cita(s) pendiente(s); reagéndalas o cancélalas antes de desactivarlo");
        }

        paciente.setEstado(EstadoPaciente.DESACTIVADO);
    }

    @Transactional
    public void reactivar(Long id) {
        Paciente paciente = buscarPaciente(id);
        if (paciente.getEstado() == EstadoPaciente.ACTIVO) {
            throw new ReglaNegocioException("El paciente con id " + id + " ya está activo");
        }
        paciente.setEstado(EstadoPaciente.ACTIVO);
    }

    @Transactional
    public PacienteDetalleDTO actualizarFoto(Long id, MultipartFile archivo) {
        Paciente paciente = buscarPaciente(id);

        String rutaAnterior = paciente.getFotoRuta();
        String rutaNueva = fileStorageService.guardarImagen(archivo, "pacientes/" + id);
        paciente.setFotoRuta(rutaNueva);

        fileStorageService.limpiarAlTerminarTransaccion(rutaAnterior, rutaNueva);

        return aDetalle(paciente);
    }

    public Resource obtenerFoto(Long id) {
        Paciente paciente = buscarPaciente(id);

        if (paciente.getFotoRuta() == null) {
            throw new RecursoNoEncontradoException("Foto del paciente", id);
        }

        return fileStorageService.cargar(paciente.getFotoRuta())
                .orElseThrow(() -> new RecursoNoEncontradoException("Foto del paciente", id));
    }

    // --------------- Ayudantes privados ----------------
    private Paciente buscarPaciente(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente", id));
    }

    private EntidadFederativa validarYObtenerEntidad(PacienteRequestDTO dto, Long idActual) {
        // 1. CURP única (solo si viene)
        if (dto.curp() != null) {
            Long excluir = (idActual == null) ? 0L : idActual;
            if (pacienteRepository.existsByCurpAndIdNot(dto.curp(), excluir)) {
                throw new ReglaNegocioException("Ya existe un paciente con la CURP " + dto.curp());
            }
        }

        // 2. La entidad debe existir en el catálogo
        EntidadFederativa entidad = entidadFederativaRepository.findById(dto.entidadNacimientoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Entidad federativa", dto.entidadNacimientoId()));

        // 3. La CURP debe coincidir con los datos capturados
        ValidadorCurp.validarCoherencia(
                dto.curp(), dto.fechaNacimiento(), dto.sexo(), entidad.getAbreviaturaCurp());

        return entidad;
    }

    private EstadoCivil buscarEstadoCivil(Short id) {
        if (id == null) {
            return null;
        }
        return estadoCivilRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado civil", id));
    }

    private EntidadFederativa buscarEntidadOpcional(Short id) {
        if (id == null) {
            return null;
        }
        return entidadFederativaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entidad federativa", id));
    }

    private boolean puedeVerDatosSensibles(){
        return usuarioActual.tieneRol(Rol.DOCTOR);
    }

    /** Completo para DOCTOR; sin datos sensibles para los demás roles (LFPDPPP). */
    private PacienteDetalleDTO aDetalle(Paciente paciente) {
        return puedeVerDatosSensibles()
                ? pacienteMapper.toResponse(paciente)
                : pacienteMapper.toAdministrativo(paciente);
    }

}
