package com.shalom.negocio.dto;

import java.time.LocalDate;

import com.shalom.negocio.enums.Rol;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public  class UsuarioResponse {

    private Integer id;
    private String nombre1;
    private String nombre2;
    private String apellido1;
    private String apellido2;
    private String correo;
    private String telefono;
    private Rol rol;
    private LocalDate fechaRegistro;

}
