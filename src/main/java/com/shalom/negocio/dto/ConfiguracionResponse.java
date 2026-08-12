package com.shalom.negocio.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfiguracionResponse {

    private Integer id;
    private Integer duracionEntreCitas;
    private String politicaCancelacion;
}