package com.tienda.inventario_service.service;

import com.tienda.inventario_service.model.MovimientoInventario;
import com.tienda.inventario_service.repository.MovimientoInventarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioService.class);

    @Autowired
    private MovimientoInventarioRepository repository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${producto.service.url}")
    private String productoServiceUrl;

    public List<MovimientoInventario> listar() {
        return repository.findAll();
    }

    public MovimientoInventario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Movimiento no encontrado con id: " + id));
    }

    public List<MovimientoInventario> buscarPorProducto(Long productoId) {
        return repository.findByProductoId(productoId);
    }

    // Regla de negocio: calcula el stock actual como (entradas - salidas)
    public int calcularStock(Long productoId) {
        List<MovimientoInventario> movimientos = repository.findByProductoId(productoId);
        int stock = 0;
        for (MovimientoInventario m : movimientos) {
            if (m.getTipo() == MovimientoInventario.TipoMovimiento.ENTRADA) {
                stock += m.getCantidad();
            } else {
                stock -= m.getCantidad();
            }
        }
        return stock;
    }

    public MovimientoInventario registrarMovimiento(MovimientoInventario movimiento) {
        // Validar que el producto exista en producto-service
        try {
            webClientBuilder.build()
                    .get()
                    .uri(productoServiceUrl + "/productos/" + movimiento.getProductoId())
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
        } catch (Exception e) {
            log.error("No se pudo validar el producto {} en producto-service: {}", movimiento.getProductoId(), e.getMessage());
            throw new RuntimeException("El producto con id " + movimiento.getProductoId() + " no existe.");
        }

        // Regla de negocio: no permitir salida si no hay stock suficiente
        if (movimiento.getTipo() == MovimientoInventario.TipoMovimiento.SALIDA) {
            int stockActual = calcularStock(movimiento.getProductoId());
            if (movimiento.getCantidad() > stockActual) {
                log.warn("Intento de salida sin stock suficiente. Producto: {}, stock actual: {}, solicitado: {}",
                        movimiento.getProductoId(), stockActual, movimiento.getCantidad());
                throw new RuntimeException("Stock insuficiente. Stock actual: " + stockActual
                        + ", cantidad solicitada: " + movimiento.getCantidad());
            }
        }

        MovimientoInventario guardado = repository.save(movimiento);
        log.info("Movimiento de inventario registrado: producto={}, tipo={}, cantidad={}",
                guardado.getProductoId(), guardado.getTipo(), guardado.getCantidad());
        return guardado;
    }
}
