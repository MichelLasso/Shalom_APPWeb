package com.shalom.negocio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.Configuracion;

@Repository
public interface ConfiguracionRepository extends JpaRepository<Configuracion, Integer>{
    // Obtener la primera configuración registrada
    Optional<Configuracion> findFirstByOrderByIdAsc();
}
