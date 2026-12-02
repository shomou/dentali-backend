package com.dentali.dentali_rest.seguridad;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * En cada petición con sesión, verifica que el usuario siga ACTIVO en la BD.
 * Si lo desactivaron, destruye su sesión: la petición sigue como anónima y la regla de URL responde 401.
 * NO lleva @Component: se registra a mano en SeguridadConfig (ver nota).
 */

@RequiredArgsConstructor 
public class UsuarioVigenteFilter extends OncePerRequestFilter{

    private final UsuarioRepository usuarioRepository;

    @Override 
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
     throws ServletException, IOException{
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
         if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario
                && !usuarioRepository.existsByIdAndEstado(usuario.id(), EstadoUsuario.ACTIVO)) {
            HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();                      // la sesión deja de existir en el servidor
            }
            SecurityContextHolder.clearContext();          // esta petición ya no tiene usuario
        }

        chain.doFilter(request, response); 

    }

}
