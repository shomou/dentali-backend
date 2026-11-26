package com.dentali.dentali_rest.common.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter     
public class ArchivoInvalidoException extends RuntimeException{

    private final HttpStatus estado;

    public ArchivoInvalidoException(String mensaje, HttpStatus estado){
        super(mensaje);

        this.estado = estado;
    }

}
