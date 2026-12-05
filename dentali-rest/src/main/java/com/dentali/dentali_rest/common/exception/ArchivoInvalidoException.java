package com.dentali.dentali_rest.common.exception;

import java.io.Serial;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter     
public class ArchivoInvalidoException extends RuntimeException{
	
	@Serial
    private static final long serialVersionUID = 1L;

    private final HttpStatus estado;

    public ArchivoInvalidoException(String mensaje, HttpStatus estado){
        super(mensaje);

        this.estado = estado;
    }

}
