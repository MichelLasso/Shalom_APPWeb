package com.shalom.negocio.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServicioCitaResponse {

    private Integer servicioId;
    private String nombre;
    private BigDecimal precio;
    private Integer duracion;
    private BigDecimal totalPagar;
}