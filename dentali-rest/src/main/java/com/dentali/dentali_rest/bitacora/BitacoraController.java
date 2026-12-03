package com.dentali.dentali_rest.bitacora;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dentali.dentali_rest.bitacora.dto.RegistroAccesoResponseDTO;
import com.dentali.dentali_rest.common.dto.PaginaResponseDTO;

import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
public class BitacoraController {

    private final BitacoraService bitacoraService;

    /** ADMIN: cualquier paciente. DOCTOR: solo los que atiende (lo decide el servicio) */
    @GetMapping("/api/pacientes/{pacienteId}/bitacora")
    public PaginaResponseDTO<RegistroAccesoResponseDTO> porPaciente(
            @PathVariable Long pacienteId,
            @PageableDefault (size = 20) Pageable pageable){
        return PaginaResponseDTO.de(bitacoraService.porPaciente(pacienteId, pageable));
    }

    /** Solo ADMIN: todo lo que hizo un usuario. */
    @GetMapping("/api/bitacora")
    public PaginaResponseDTO<RegistroAccesoResponseDTO> porUsuario(
            @RequestParam Long usuarioId,
            @PageableDefault(size = 20) Pageable pageable) {
        return PaginaResponseDTO.de(bitacoraService.porUsuario(usuarioId, pageable));
    }
}
