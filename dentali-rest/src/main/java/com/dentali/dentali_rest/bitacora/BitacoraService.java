package com.dentali.dentali_rest.bitacora;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.dentali.dentali_rest.bitacora.dto.RegistroAccesoResponseDTO;
import com.dentali.dentali_rest.consultas.ConsultaRepository;
import com.dentali.dentali_rest.historiaclinica.HistoriaClinicaRepository;
import com.dentali.dentali_rest.seguridad.Rol;
import com.dentali.dentali_rest.seguridad.UsuarioActual;
import com.dentali.dentali_rest.seguridad.UsuarioAutenticado;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * Único punto que escribe en la bitácora de accesos (NOM-024).
 * Corre en su PROPIA transacción: funciona aunque quien lo llame esté en readOnly,
 * y el registro queda aunque la operación principal falle después.
 */
@Service
@RequiredArgsConstructor
public class BitacoraService {

    private final RegistroAccesoRepository repository;
    private final UsuarioActual usuarioActual;
    private final HttpServletRequest request;   // proxy: en cada llamada apunta a la petición actual
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final ConsultaRepository consultaRepository;


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(AccionBitacora accion, RecursoBitacora recurso,
                          Long recursoId, Long pacienteId) {

        UsuarioAutenticado usuario = usuarioActual.obtener();

        RegistroAcceso registro = new RegistroAcceso(
                usuario.id(),
                usuario.username(),
                accion,
                recurso,
                recursoId,
                pacienteId,
                request.getRemoteAddr());

        repository.save(registro);
    }

    @Transactional(readOnly = true)
    public Page<RegistroAccesoResponseDTO> porPaciente(Long pacienteId, Pageable pageable){
        verificarQueAtiende(pacienteId);

        return repository.findByPacienteIdOrderByFechaDescIdDesc(pacienteId, pageable)
                .map(this::aDto);
    }

     /** Solo ADMIN: la regla de URL lo garantiza. */
    @Transactional(readOnly = true)
    public Page<RegistroAccesoResponseDTO> porUsuario(Long usuarioId, Pageable pageable) {
        return repository.findByUsuarioIdOrderByFechaDescIdDesc(usuarioId, pageable)
                .map(this::aDto);
    }

    //------------- Ayudantes --------------------
    /** ADMIN ve cualquier paciente: un DOCTOR solo los que atiende (abrio su historia clínic o tiene consultas) */
    private void verificarQueAtiende(Long pacienteId) {
        if(usuarioActual.tieneRol(Rol.ADMIN)){
            return; // ADMIN ve cualquier paciente
        }

        Long doctorId = usuarioActual.obtener().doctorId();
        boolean atiende = doctorId != null 
                && (historiaClinicaRepository.existsByPacienteIdAndDoctorAperturaId(pacienteId, doctorId)
                || consultaRepository.existsByHistoriaClinicaPacienteIdAndDoctorId(pacienteId, doctorId));
        
        if(!atiende){
            throw new AccessDeniedException(
                    "Solo puedes consultar la bitácora de los pacientes que atiendes");
        }

    }

    private RegistroAccesoResponseDTO aDto(RegistroAcceso r) {
        return new RegistroAccesoResponseDTO(r.getId(), r.getFecha(), r.getUsername(),
                r.getAccion(), r.getRecurso(), r.getRecursoId(), r.getPacienteId(), r.getIp());
    }

}