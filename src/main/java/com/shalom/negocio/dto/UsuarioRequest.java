package com.shalom.negocio.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequest {

    @NotBlank (message = "El nombre es obligatorio")
    private String nombre1;

    private String nombre2;

    @NotBlank (message = "El primer apellido es obligatorio")
    private String apellido1;

    private String apellido2;

    @NotBlank (message = "El correo es obligatorio")
    @Email (message = "El correo no tiene un formato válido")
    private String correo;

    @NotBlank (message = "La contraseña es obligatoria")
    @Size(min=8, message = "La contraseña debe tener mínimo 8 caracteres") 
    private String contraseña;

    @NotBlank (message = "El telefono es obligatorio")
    private String telefono;

}
