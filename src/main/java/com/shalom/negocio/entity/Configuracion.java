package com.shalom.negocio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "configuracion")

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class Configuracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "duracion_entre_citas", nullable = false)
    private Integer duracionEntreCitas;

    @Column(name = "politica_cancelacion", nullable = false , length = 200)
    private String politicaCancelacion;
}
