package com.dentali.dentali_rest.seguridad;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dentali.dentali_rest.common.exception.RecursoNoEncontradoException;
import com.dentali.dentali_rest.common.exception.ReglaNegocioException;
import com.dentali.dentali_rest.doctores.Doctor;
import com.dentali.dentali_rest.doctores.DoctorRepository;
import com.dentali.dentali_rest.doctores.EstadoDoctor;
import com.dentali.dentali_rest.seguridad.dto.CambiarPasswordDTO;
import com.dentali.dentali_rest.seguridad.dto.RestablecerPasswordDTO;
import com.dentali.dentali_rest.seguridad.dto.UsuarioRequestDTO;
import com.dentali.dentali_rest.seguridad.dto.UsuarioResponseDTO;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional (readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> listar(){
        return usuarioRepository.findAll().stream().map(this::aDto).toList();
    }


    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        String username = DentaliUserDetailsService.normalizarUsername(dto.username());
        if (usuarioRepository.existsByUsername(username)) {
            throw new ReglaNegocioException("Ya existe un usuario '" + username + "'");
        }

        Doctor doctor = validarDoctor(dto);

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario.setDoctor(doctor);
        usuario.getRoles().addAll(dto.roles());

        return aDto(usuarioRepository.save(usuario));
    }

    @Transactional
    public void desactivar(Long id, Long idUsuarioConectado) {
        if (id.equals(idUsuarioConectado)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        Usuario usuario = buscar(id);
        if (!usuario.estaActivo()) {
            throw new ReglaNegocioException("El usuario con id " + id + " ya está desactivado");
        }
        usuario.setEstado(EstadoUsuario.DESACTIVADO);
    }

    @Transactional
    public void reactivar(Long id) {
        Usuario usuario = buscar(id);
        if (usuario.estaActivo()) {
            throw new ReglaNegocioException("El usuario con id " + id + " ya está activo");
        }
        usuario.setEstado(EstadoUsuario.ACTIVO);
    }

    @Transactional 
    public void cambiarPropia(Long idUsuarioConectado, CambiarPasswordDTO dto){
        Usuario usuario = buscar(idUsuarioConectado);
        if(!passwordEncoder.matches(dto.passwordActual(), usuario.getPasswordHash())){
            throw new ReglaNegocioException("La contraseña actual no coincide");
        }

        if(passwordEncoder.matches(dto.passwordNueva(), usuario.getPasswordHash())){
            throw new ReglaNegocioException("La contraseña debe ser distinta de la anterior");
        }

        usuario.setPasswordHash(passwordEncoder.encode(dto.passwordNueva()));
    }

    @Transactional 
    public void restablecer(Long id, RestablecerPasswordDTO dto){
        Usuario usuario = buscar(id);
        usuario.setPasswordHash(passwordEncoder.encode(dto.passwordNueva()));

    }

    // ---------------- Ayudantes -------------------

    /** La regla que el CHECK de la V11 no podía ver: DOCTOR ⇔ doctorId. */
    private Doctor validarDoctor(UsuarioRequestDTO dto) {
        boolean esDoctor = dto.roles().contains(Rol.DOCTOR);

        if (!esDoctor) {
            if (dto.doctorId() != null) {
                throw new ReglaNegocioException("Solo un usuario con rol DOCTOR puede ligarse a un doctor");
            }
            return null;
        }
        if (dto.doctorId() == null) {
            throw new ReglaNegocioException("Un usuario con rol DOCTOR debe indicar su doctorId");
        }
        Doctor doctor = doctorRepository.findById(dto.doctorId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Doctor", dto.doctorId()));
        if (doctor.getEstado() != EstadoDoctor.ACTIVO) {
            throw new ReglaNegocioException("El doctor con id " + dto.doctorId() + " está desactivado");
        }
        if (usuarioRepository.existsByDoctorId(dto.doctorId())) {
            throw new ReglaNegocioException("El doctor con id " + dto.doctorId() + " ya tiene una cuenta de usuario");
        }
        return doctor;
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
    
    private UsuarioResponseDTO aDto(Usuario u) {
        return new UsuarioResponseDTO(u.getId(), u.getUsername(), u.getEstado().name(),
                u.getDoctor() != null ? u.getDoctor().getId() : null,
                u.getRoles().stream().map(Rol::name).collect(Collectors.toSet()),
                u.getFechaCreacion());
    }

}
