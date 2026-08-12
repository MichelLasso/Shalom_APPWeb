package com.shalom.negocio.dto;

import java.time.LocalTime;

import com.shalom.negocio.enums.DiaSemana;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HorarioResponse {

    private Integer id;
    private DiaSemana diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Boolean activo;
}