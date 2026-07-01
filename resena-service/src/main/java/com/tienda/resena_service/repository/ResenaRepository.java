package com.tienda.resena_service.repository;

import com.tienda.resena_service.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByProductoId(Long productoId);
    Optional<Resena> findByProductoIdAndUsuarioId(Long productoId, Long usuarioId);
}
