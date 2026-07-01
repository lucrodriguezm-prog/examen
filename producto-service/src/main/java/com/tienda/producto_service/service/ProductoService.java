package com.tienda.producto_service.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tienda.producto_service.model.Producto;
import com.tienda.producto_service.repository.ProductoRepository;

@Service
public class ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoService.class);

    @Autowired
    private ProductoRepository repository;

    public List<Producto> listar() {
        return repository.findAll();
    }

    public Producto guardar(Producto producto) {
        Producto guardado = repository.save(producto);
        log.info("Producto guardado: id={}, nombre={}, stock={}", guardado.getId(), guardado.getNombre(), guardado.getStock());
        return guardado;
    }

    public Optional<Producto> buscar(Long id) {
        return repository.findById(id);
    }

    // Regla de negocio: no permitir que el stock de un producto quede negativo
    public Producto reducirStock(Long id, int cantidad) {
        Producto producto = repository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Producto no encontrado con id: " + id));

        if (producto.getStock() < cantidad) {
            log.warn("Intento de reducir stock del producto {} en {} unidades, pero solo hay {}",
                    id, cantidad, producto.getStock());
            throw new RuntimeException("Stock insuficiente para el producto " + producto.getNombre()
                    + ". Disponible: " + producto.getStock() + ", solicitado: " + cantidad);
        }

        producto.setStock(producto.getStock() - cantidad);
        Producto actualizado = repository.save(producto);
        log.info("Stock del producto {} reducido en {}. Stock restante: {}", id, cantidad, actualizado.getStock());
        return actualizado;
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
        log.info("Producto {} eliminado", id);
    }
}
