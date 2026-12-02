package com.dentali.dentali_rest.seguridad;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.doctores.DoctorRepository;
import com.dentali.dentali_rest.doctores.EstadoDoctor;

import lombok.RequiredArgsConstructor;
/** Responde "quién está conectado" y "Cual es sui doctor" */
@Component 
@RequiredArgsConstructor 
public class UsuarioActual {

    private final DoctorRepository doctorRepository;

    public UsuarioAutenticado obtener(){
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if(autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioAutenticado usuarioAutenticado){
            return usuarioAutenticado;
        } 
            throw new IllegalStateException("No hay un usuario autenticado");
        
    }

    /** El doctor del usuario conectado. 403 si el usuario no es doctor */
    public Doctor doctorActivo(){
        Long doctorId = obtener().doctorId();
        if(doctorId == null){
            throw new AccessDeniedException("Solo un usuario ligado a un doctor puede realizar esta operación");
        }
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Doctor", doctorId));
        if (doctor.getEstado() != EstadoDoctor.ACTIVO) {
            throw new ReglaNegocioException("Tu registro de doctor está desactivado");
        }
        return doctor;
    }

    public boolean tieneRol(Rol rol) {
        return obtener().authorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_" + rol.name()));
    }
}
