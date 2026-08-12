package com.shalom.negocio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CitaResponse {

    private Integer id;
    private LocalDate fechaCita;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String estado;
    private String estadoPago;
    private String observaciones;

    private Integer usuarioId;

    private BigDecimal totalPagar;

    private List<ServicioCitaResponse> servicios;
}