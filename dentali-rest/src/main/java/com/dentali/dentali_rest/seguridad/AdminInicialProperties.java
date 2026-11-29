package com.dentali.dentali_rest.seguridad;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties (prefix = "dentali.admin")
public record AdminInicialProperties(String username, String password) {}
