package com.shalom.negocio.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DiaDescansoRequest {

    // Fecha en la que comienza el período de descanso
    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    // Fecha en la que termina el período de descanso
    @NotNull(message = "La fecha de finalización es obligatoria")
    private LocalDate fechaFin;

    // Motivo del período de descanso; es opcional
    @Size(max = 200, message = "El motivo no puede superar los 200 caracteres")
    private String motivo;
}