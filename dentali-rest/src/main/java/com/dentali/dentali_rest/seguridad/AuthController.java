package com.dentali.dentali_rest.seguridad;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dentali.dentali_rest.seguridad.dto.CambiarPasswordDTO;
import com.dentali.dentali_rest.seguridad.dto.LoginRequestDTO;
import com.dentali.dentali_rest.seguridad.dto.UsuarioActualDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioService usuarioService;

    /** Fuerza que el servidor entregue la cookie XSRF-TOKEN (primer paso del frontend). */
    @GetMapping("/csrf")
    public Map<String, String> csrf(HttpServletRequest request) {
        DeferredCsrfToken diferido = (DeferredCsrfToken) request.getAttribute(DeferredCsrfToken.class.getName());
        CsrfToken token = diferido.get();          // el token "crudo": el mismo valor que va en la cookie
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }

    @PostMapping("/login")
    public UsuarioActualDTO login(@Valid @RequestBody LoginRequestDTO dto,
                                  HttpServletRequest request, HttpServletResponse response) {
        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        DentaliUserDetailsService.normalizarUsername(dto.username()), dto.password()));

        // Defensa contra session fixation: si ya había una sesión, cambiarle el id
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, request, response);   // guarda la sesión

        return aDto((UsuarioAutenticado) autenticacion.getPrincipal());
    }

    /** ¿Quién soy? Angular lo llama al cargar la página para saber si hay sesión. */
    @GetMapping("/yo")
    public UsuarioActualDTO yo(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return aDto(usuario);
    }

    private UsuarioActualDTO aDto(UsuarioAutenticado usuario) {
        return new UsuarioActualDTO(usuario.id(), usuario.username(), usuario.doctorId(),
                usuario.authorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .map(a -> a.replace("ROLE_", ""))
                        .collect(Collectors.toSet()));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> cambiarPassword(@AuthenticationPrincipal UsuarioAutenticado usuario, 
                                @Valid @RequestBody CambiarPasswordDTO dto) {
        
        usuarioService.cambiarPropia(usuario.id(), dto);

        return ResponseEntity.noContent().build();
        
    }

}
