package com.shalom.negocio.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServicioResponse {

    private Integer id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer duracion;
    private Boolean estado;
    
}
