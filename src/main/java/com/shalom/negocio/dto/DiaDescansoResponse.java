package com.shalom.negocio.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DiaDescansoResponse {

    // Identificador del período de descanso
    private Integer id;

    // Fecha de inicio
    private LocalDate fechaInicio;

    // Fecha de finalización
    private LocalDate fechaFin;

    // Motivo del descanso
    private String motivo;
}