package com.dentali.dentali_rest.bitacora;

import org.springframework.data.repository.Repository;

public interface RegistroAccesoRepository extends Repository<RegistroAcceso, Long> {

    RegistroAcceso save(RegistroAcceso registroAcceso);

}
