package com.dentali.dentali_rest.seguridad;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>{

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByIdAndEstado(Long id, EstadoUsuario estado);

}
