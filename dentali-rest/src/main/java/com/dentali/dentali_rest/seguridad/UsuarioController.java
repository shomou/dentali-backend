package com.dentali.dentali_rest.seguridad;



import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.dentali.dentali_rest.seguridad.dto.RestablecerPasswordDTO;
import com.dentali.dentali_rest.seguridad.dto.UsuarioRequestDTO;
import com.dentali.dentali_rest.seguridad.dto.UsuarioResponseDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping ("/api/usuarios")
@RequiredArgsConstructor 
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping 
    public List<UsuarioResponseDTO> listar(){
        return usuarioService.listar();
    }

    @PostMapping 
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto){
        UsuarioResponseDTO creado = usuarioService.crear(dto);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Void> desactivar(@PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado conectado)
    {
        usuarioService.desactivar(id, conectado.id());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<Void> reactivar(@PathVariable Long id) {
        usuarioService.reactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> restablecerPassword(@PathVariable Long id,
                                                    @Valid @RequestBody RestablecerPasswordDTO dto) {
        usuarioService.restablecer(id, dto);
        return ResponseEntity.noContent().build();
    }
        
}
