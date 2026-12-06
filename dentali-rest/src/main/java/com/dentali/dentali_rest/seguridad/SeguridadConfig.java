package com.dentali.dentali_rest.seguridad;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration 
public class SeguridadConfig {

    @Bean 
    public PasswordEncoder passwordEncoder(){
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }


    /** Verifica usuario + contraseña contra tu BD. Lo usa el AuthController. */
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(userDetailsService);
        proveedor.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(proveedor);
    }

    /** Dónde vive el usuario conectado entre peticiones: en la sesión HTTP. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http,
                                               SecurityContextRepository securityContextRepository,
                                               @Qualifier ("handlerExceptionResolver") HandlerExceptionResolver resolver,
                                               UsuarioRepository usuarioRepository)
            throws Exception {
        http
            .addFilterAfter(new UsuarioVigenteFilter(usuarioRepository), SecurityContextHolderFilter.class)
            .authorizeHttpRequests(reglas -> reglas
                // ------ Públicas ----------
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET,"/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/auth/login").permitAll()

                // ------ Sólo Admin ----------
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/api/bitacora/**").hasRole("ADMIN")
                .requestMatchers("/api/pacientes/*/bitacora").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers(HttpMethod.POST,"/api/doctores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,"/api/doctores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH,"/api/doctores/**").hasRole("ADMIN")
                
                // ------ Sólo Doctor ----------
                .requestMatchers("/api/pacientes/*/historia-clinica/**").hasRole("DOCTOR")
                .requestMatchers("/api/pacientes/*/consultas/**").hasRole("DOCTOR")
                .requestMatchers("/api/pacientes/*/estudios/**").hasRole("DOCTOR")
                .requestMatchers("/api/consultas/**").hasRole("DOCTOR")
                .requestMatchers("/api/estudios/**").hasRole("DOCTOR")


                 // ---------- Administrativo: cualquier rol del personal ----------
                .requestMatchers(HttpMethod.POST, "/api/citas/*/atender").hasRole("DOCTOR")
                .requestMatchers("/api/citas/**").hasAnyRole("RECEPCION", "ADMIN")
                .requestMatchers("/api/mi-agenda/**").hasRole("DOCTOR")
                .requestMatchers("/api/pacientes/**").hasAnyRole("RECEPCION", "DOCTOR", "ADMIN")
                .requestMatchers("/api/doctores/**").hasAnyRole("RECEPCION", "DOCTOR", "ADMIN")
                .requestMatchers("/api/catalogos/**").authenticated()

                // ---------- Todo lo demás: sesión obligatoria ----------     
                .anyRequest().authenticated()                      // todo lo demás: sesión obligatoria
            )
            .csrf(csrf -> csrf.spa())                              // cookie XSRF-TOKEN + header X-XSRF-TOKEN
            .securityContext(contexto -> contexto.securityContextRepository(securityContextRepository))
            .formLogin(AbstractHttpConfigurer::disable)            // usamos nuestro propio login JSON
            .httpBasic(AbstractHttpConfigurer::disable)            // adiós a curl -u
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
            .exceptionHandling(errores -> errores
                // 401 y 403 los responde tu GlobalExceptionHandler; si no puede, el respaldo manda el código
                .authenticationEntryPoint((req, res, ex) -> {
                    if (resolver.resolveException(req, res, null, ex) == null) {
                        res.sendError(401);
                    }
                })
                .accessDeniedHandler((req, res, ex) -> {
                    if (resolver.resolveException(req, res, null, ex) == null) {
                        res.sendError(403);
                    }
                }));

        return http.build();
    }

}
