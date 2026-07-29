package com.shalom.negocio.entity;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "servicio")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 200)
    private String descripcion;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer duracion;

    @Column(nullable = false)
    private Boolean estado= true;

    @OneToMany(mappedBy = "servicio")
    private List<CitaServicio> citaServicios;
}
