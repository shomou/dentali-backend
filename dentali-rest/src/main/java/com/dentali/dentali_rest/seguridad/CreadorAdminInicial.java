package com.dentali.dentali_rest.seguridad;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Si la tabla usuarios está vacía, crea el primer ADMIN con DENTALI_ADMIN_USERNAME / DENTALI_ADMIN_PASSWORD.
 * Así ninguna contraseña vive en el código, en el YAML ni en una migración.
 */
@Slf4j 
@Component 
@RequiredArgsConstructor 
public class CreadorAdminInicial implements  ApplicationRunner {

    private static final int LONGITUD_MINIMA = 12;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminInicialProperties propiedades;

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;                                           // ya hay usuarios: no hacer nada
        }
        String username = DentaliUserDetailsService.normalizarUsername(propiedades.username());
        String password = propiedades.password();

        if (username == null || username.isBlank() || password == null || password.length() < LONGITUD_MINIMA) {
            log.warn("No hay usuarios en la BD. Define DENTALI_ADMIN_USERNAME y DENTALI_ADMIN_PASSWORD "
                    + "(mínimo {} caracteres) para crear el primer administrador.", LONGITUD_MINIMA);
            return;
        }

        Usuario admin = new Usuario();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.getRoles().add(Rol.ADMIN);
        usuarioRepository.save(admin);

        log.info("Administrador inicial '{}' creado.", username);     // NUNCA loguear la contraseña
    }

}
