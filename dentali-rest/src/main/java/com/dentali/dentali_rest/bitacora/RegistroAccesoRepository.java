package com.dentali.dentali_rest.bitacora;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

public interface RegistroAccesoRepository extends Repository<RegistroAcceso, Long> {

    RegistroAcceso save(RegistroAcceso registroAcceso);

    Page<RegistroAcceso> findByPacienteIdOrderByFechaDescIdDesc(Long pacienteId, Pageable pageable);

    Page<RegistroAcceso> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId, Pageable pageable);

}
