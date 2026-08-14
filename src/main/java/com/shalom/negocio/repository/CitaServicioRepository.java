package com.shalom.negocio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.CitaServicio;

@Repository
public interface CitaServicioRepository extends JpaRepository<CitaServicio, Integer>{
    // Obtener los servicios asociados a una cita
    List<CitaServicio> findByCitaId(Integer citaId);
}
