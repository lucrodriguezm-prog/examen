package com.tienda.carritoo_service.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tienda.carritoo_service.model.Carrito;
import com.tienda.carritoo_service.repository.CarritoRepository;

@Service
public class CarritoService {

    private static final Logger log = LoggerFactory.getLogger(CarritoService.class);

    @Autowired
    private CarritoRepository repository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${producto.service.url}")
    private String productoServiceUrl;

    public List<Carrito> listar() {
        return repository.findAll();
    }

    public Optional<Carrito> buscar(Long id) {
        return repository.findById(id);
    }

    // Regla de negocio: no se puede agregar al carrito una cantidad mayor al stock disponible
    public Carrito guardar(Carrito carrito) {
        Integer stockDisponible = obtenerStockProducto(carrito.getProductoId());

        if (stockDisponible == null) {
            log.error("No se pudo validar el producto {} en producto-service", carrito.getProductoId());
            throw new RuntimeException("El producto con id " + carrito.getProductoId() + " no existe.");
        }

        if (carrito.getCantidad() > stockDisponible) {
            log.warn("Intento de agregar al carrito {} unidades del producto {}, pero solo hay {} en stock",
                    carrito.getCantidad(), carrito.getProductoId(), stockDisponible);
            throw new RuntimeException("Stock insuficiente. Disponible: " + stockDisponible
                    + ", solicitado: " + carrito.getCantidad());
        }

        Carrito guardado = repository.save(carrito);
        log.info("Carrito guardado: usuario={}, producto={}, cantidad={}",
                guardado.getUsuarioId(), guardado.getProductoId(), guardado.getCantidad());
        return guardado;
    }

    @SuppressWarnings("unchecked")
    private Integer obtenerStockProducto(Long productoId) {
        try {
            Map<String, Object> producto = webClientBuilder.build()
                    .get()
                    .uri(productoServiceUrl + "/productos/" + productoId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (producto == null || producto.get("stock") == null) return null;
            return Integer.valueOf(producto.get("stock").toString());
        } catch (Exception e) {
            log.error("Error al consultar producto-service para el producto {}: {}", productoId, e.getMessage());
            return null;
        }
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
        log.info("Item de carrito {} eliminado", id);
    }
}
