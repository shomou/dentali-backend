package com.dentali.dentali_rest.seguridad;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class DentaliUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public static String normalizarUsername(String username){
        return username == null ? null : username.strip().toLowerCase(Locale.ROOT);
    }

    @Override 
    @Transactional (readOnly = true)
    public UserDetails loadUserByUsername(String username){
        Usuario usuario = usuarioRepository.findByUsername(normalizarUsername(username))
                        .orElseThrow(()-> new UsernameNotFoundException("Usuario o Contraseña incorrecto")); 
        
        Set<GrantedAuthority> autoridades = usuario.getRoles().stream()
                        .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.name()))
                        .collect(Collectors.toSet());
        
        Long doctorId = usuario.getDoctor() != null ? usuario.getDoctor().getId() : null;

        return new UsuarioAutenticado(usuario.getId(), usuario.getUsername(), usuario.getPasswordHash(), doctorId, usuario.estaActivo(), autoridades);
    }


}
