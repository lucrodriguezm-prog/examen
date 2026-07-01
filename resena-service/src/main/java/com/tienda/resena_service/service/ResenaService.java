package com.tienda.resena_service.service;

import com.tienda.resena_service.model.Resena;
import com.tienda.resena_service.repository.ResenaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ResenaService {

    private static final Logger log = LoggerFactory.getLogger(ResenaService.class);

    @Autowired
    private ResenaRepository repository;

    public List<Resena> buscarPorProducto(Long productoId) {
        return repository.findByProductoId(productoId);
    }

    public Resena buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Reseña no encontrada con id: " + id));
    }

    // Regla de negocio: un usuario no puede reseñar el mismo producto dos veces
    public Resena crear(Resena resena) {
        boolean yaExiste = repository.findByProductoIdAndUsuarioId(
                resena.getProductoId(), resena.getUsuarioId()).isPresent();

        if (yaExiste) {
            log.warn("Usuario {} intentó reseñar dos veces el producto {}", resena.getUsuarioId(), resena.getProductoId());
            throw new RuntimeException("El usuario " + resena.getUsuarioId()
                    + " ya ha reseñado el producto " + resena.getProductoId() + ".");
        }

        Resena guardada = repository.save(resena);
        log.info("Reseña creada: producto={}, usuario={}, calificacion={}",
                guardada.getProductoId(), guardada.getUsuarioId(), guardada.getCalificacion());
        return guardada;
    }

    // Regla de negocio: calcular promedio de calificación de un producto
    public double promedioCalificacion(Long productoId) {
        List<Resena> resenas = repository.findByProductoId(productoId);
        if (resenas.isEmpty()) return 0.0;
        return resenas.stream()
                .mapToInt(Resena::getCalificacion)
                .average()
                .orElse(0.0);
    }

    public void eliminar(Long id) {
        Resena resena = buscarPorId(id);
        repository.delete(resena);
        log.info("Reseña {} eliminada", id);
    }
}
