package com.shalom.negocio.exception;

public class CorreoYaRegistradoException extends RuntimeException{
    public CorreoYaRegistradoException(String mensaje) {
        super(mensaje);
    }
}
