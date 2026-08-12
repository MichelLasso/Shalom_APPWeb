package com.shalom.negocio.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfiguracionRequest {

    @NotNull(message = "La duración entre citas es obligatoria")
    @Min(value = 0, message = "La duración entre citas no puede ser negativa")
    @Max(value = 120, message = "La duración entre citas no puede superar los 120 minutos")
    private Integer duracionEntreCitas;

    @NotBlank(message = "La política de cancelación es obligatoria")
    private String politicaCancelacion;
}