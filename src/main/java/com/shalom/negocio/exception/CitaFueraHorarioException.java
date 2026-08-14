package com.shalom.negocio.exception;

public class CitaFueraHorarioException extends RuntimeException {

    public CitaFueraHorarioException(String mensaje) {
        super(mensaje);
    }
}