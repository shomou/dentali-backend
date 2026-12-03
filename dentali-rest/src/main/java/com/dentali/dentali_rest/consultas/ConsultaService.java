package com.dentali.dentali_rest.consultas;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentali.dentali_rest.bitacora.AccionBitacora;
import com.dentali.dentali_rest.bitacora.BitacoraService;
import com.dentali.dentali_rest.bitacora.RecursoBitacora;
import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.consultas.dto.ConsultaRequestDTO;
import com.dentali.dentali_rest.consultas.dto.ConsultaResponseDTO;
import com.dentali.dentali_rest.consultas.dto.NotaAclaratoriaRequestDTO;
import com.dentali.dentali_rest.consultas.dto.NotaAclaratoriaResponseDTO;
import com.dentali.dentali_rest.consultas.mapper.ConsultaMapper;
import com.dentali.dentali_rest.doctores.Doctor;


import com.dentali.dentali_rest.historiaclinica.HistoriaClinica;
import com.dentali.dentali_rest.historiaclinica.HistoriaClinicaRepository;
import com.dentali.dentali_rest.seguridad.UsuarioActual;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional (readOnly = true)
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final ConsultaMapper consultaMapper;
    private final NotaAclaratoriaRepository notaAclaratoriaRepository;
    private final UsuarioActual usuarioActual;

    private final BitacoraService bitacoraService;


    // --------- Consultas ---------
    public Page<ConsultaResponseDTO> listar(Long pacienteId, Pageable pageable){
        HistoriaClinica historia = buscarHisptoria(pacienteId);

        bitacoraService.registrar(AccionBitacora.CONSULTAR, RecursoBitacora.CONSULTA, null, pacienteId);

        return consultaRepository.findByHistoriaClinicaId(historia.getId(), pageable)
        .map(consultaMapper::toResponse);
    }

    public ConsultaResponseDTO obtener(Long consultaId) {

        Consulta consultaEncontrada = buscarConsulta(consultaId);

        bitacoraService.registrar(AccionBitacora.CONSULTAR, RecursoBitacora.CONSULTA, consultaId, pacienteDe(consultaEncontrada));

        return consultaMapper.toResponse(consultaEncontrada);
    }

    // ---------- Notas aclaratorias ----------
    public List<NotaAclaratoriaResponseDTO> listarNotas(Long consultaId) {
        
        Consulta consultaEncontrada = buscarConsulta(consultaId); 

        bitacoraService.registrar(AccionBitacora.CONSULTAR, RecursoBitacora.CONSULTA, consultaId, pacienteDe(consultaEncontrada));
                              // 404 si la consulta no existe
        return notaAclaratoriaRepository.findByConsultaIdOrderByFechaCreacionAsc(consultaId)
                .stream()
                .map(consultaMapper::toResponse)
                .toList();
    }

    // --------- Escritura ---------
    @Transactional
    public ConsultaResponseDTO crear(Long pacienteId, ConsultaRequestDTO dto){
        HistoriaClinica historia =  buscarHisptoria(pacienteId);
        Doctor doctor = usuarioActual.doctorActivo(); 

        Consulta consulta = consultaMapper.toEntity(dto);
        consulta.setHistoriaClinica(historia);
        consulta.setDoctor(doctor);
        if(consulta.getFechaAtencion() == null){
            consulta.setFechaAtencion(OffsetDateTime.now());
        }

        Consulta guardada = consultaRepository.save(consulta);

        bitacoraService.registrar(AccionBitacora.CREAR, RecursoBitacora.CONSULTA, guardada.getId(), pacienteId);

        return consultaMapper.toResponse(guardada);
    }

    @Transactional 
    public ConsultaResponseDTO actualizar(Long consultaId, ConsultaRequestDTO dto){
        Consulta consulta = buscarConsulta(consultaId);
        verificarBorrador(consulta);
        verificarAutor(consulta, usuarioActual.doctorActivo());  

        OffsetDateTime fechaAnterior = consulta.getFechaAtencion(); 
        consultaMapper.actualizarEntidad(dto, consulta);
        

        if(consulta.getFechaAtencion() == null){
            consulta.setFechaAtencion(fechaAnterior);

        }

        consultaRepository.flush(); // Asegura que los cambios se guarden antes de mapear a DTO

        Consulta guardada = consultaRepository.save(consulta);

        bitacoraService.registrar(AccionBitacora.MODIFICAR, RecursoBitacora.CONSULTA, guardada.getId(), pacienteDe(guardada));

        return consultaMapper.toResponse(guardada);
    }

    @Transactional 
    public void eliminar(Long consultaId){
        Consulta consulta = buscarConsulta(consultaId);
        verificarBorrador(consulta);
        verificarAutor(consulta, usuarioActual.doctorActivo());
        bitacoraService.registrar(AccionBitacora.ELIMINAR, RecursoBitacora.CONSULTA, consulta.getId(), pacienteDe(consulta));
        consultaRepository.delete(consulta);
    }

    @Transactional
    public ConsultaResponseDTO firmar(Long consultaId){
        Consulta consulta = buscarConsulta(consultaId);
        verificarAutor(consulta, usuarioActual.doctorActivo());
        consulta.firmar();
        consultaRepository.flush(); // Asegura que los cambios se guarden antes de mapear a DTO

        bitacoraService.registrar(AccionBitacora.FIRMAR, RecursoBitacora.CONSULTA, consulta.getId(), pacienteDe(consulta));

        return consultaMapper.toResponse(consulta);
    }

    @Transactional
    public NotaAclaratoriaResponseDTO agregarNota(Long consultaId, NotaAclaratoriaRequestDTO dto) {
        Consulta consulta = buscarConsulta(consultaId);
        if (!consulta.estaFirmada()) {
            throw new ReglaNegocioException(
                    "La consulta con id " + consultaId + " es un borrador: edítala directamente en lugar de agregar una nota aclaratoria");
        }
        Doctor doctor = usuarioActual.doctorActivo(); 

        NotaAclaratoria nota = new NotaAclaratoria(consulta, doctor, dto.texto().strip());

        Consulta guardada = consultaRepository.save(consulta); // Asegura que la relación se guarde antes de mapear a DTO

        bitacoraService.registrar(AccionBitacora.CREAR, RecursoBitacora.NOTA_ACLARATORIA, guardada.getId(), pacienteDe(consulta));

        return consultaMapper.toResponse(notaAclaratoriaRepository.save(nota));
    }

    // --------- Ayudantes---------
    private HistoriaClinica buscarHisptoria(Long pacienteId){
        return historiaClinicaRepository.findByPacienteId(pacienteId)
        .orElseThrow(() -> new RecursoNoEncontradoException(
            "El paciente con id " + pacienteId + " no tiene historia clínica"));
    }

    private Consulta buscarConsulta(Long id){
        return consultaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Consulta", id));
    }

    /** Capa de servicio del candado: mensaje claro antes de que llegue al trigger. */
    private void verificarBorrador(Consulta consulta) {
        if (consulta.estaFirmada()) {
            throw new ReglaNegocioException(
                    "La consulta con id " + consulta.getId() + " está firmada y no puede modificarse ni eliminarse");
        }
    }

    /** Solo quien registró la consulta puede modificarla, eliminarla o firmarla (NOM-004). */
    private void verificarAutor(Consulta consulta, Doctor doctor) {
        if (!consulta.getDoctor().getId().equals(doctor.getId())) {
            throw new AccessDeniedException(
                    "Solo el doctor que registró la consulta puede modificarla, eliminarla o firmarla");
        }
    }

    private Long pacienteDe(Consulta consulta) {
        return consulta.getHistoriaClinica().getPaciente().getId();

    }

}
