package com.dentali.dentali_rest.bitacora;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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
}