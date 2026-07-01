package com.tienda.pagos_service.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tienda.pagos_service.model.Pago;
import com.tienda.pagos_service.repository.PagoRepository;

@Service
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);

    private static final Set<String> ESTADOS_VALIDOS = Set.of("PENDIENTE", "APROBADO", "RECHAZADO");

    @Autowired
    private PagoRepository repository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${pedido.service.url}")
    private String pedidoServiceUrl;

    public List<Pago> listar() {
        return repository.findAll();
    }

    public Optional<Pago> buscar(Long id) {
        return repository.findById(id);
    }

    // Regla de negocio: el monto del pago debe coincidir con el total del pedido,
    // y el estado del pago debe ser uno de los válidos.
    public Pago guardar(Pago pago) {
        if (!ESTADOS_VALIDOS.contains(pago.getEstadoPago().toUpperCase())) {
            log.warn("Estado de pago inválido recibido: {}", pago.getEstadoPago());
            throw new RuntimeException("Estado de pago inválido: " + pago.getEstadoPago()
                    + ". Valores permitidos: " + ESTADOS_VALIDOS);
        }
        pago.setEstadoPago(pago.getEstadoPago().toUpperCase());

        Double totalPedido = obtenerTotalPedido(pago.getPedidoId());

        if (totalPedido == null) {
            log.error("No se pudo validar el pedido {} en pedido-service", pago.getPedidoId());
            throw new RuntimeException("El pedido con id " + pago.getPedidoId() + " no existe.");
        }

        if (!totalPedido.equals(pago.getMonto())) {
            log.warn("El monto del pago ({}) no coincide con el total del pedido {} ({})",
                    pago.getMonto(), pago.getPedidoId(), totalPedido);
            throw new RuntimeException("El monto del pago (" + pago.getMonto()
                    + ") no coincide con el total del pedido (" + totalPedido + ").");
        }

        Pago guardado = repository.save(pago);
        log.info("Pago registrado para el pedido {}: estado={}, monto={}",
                guardado.getPedidoId(), guardado.getEstadoPago(), guardado.getMonto());
        return guardado;
    }

    @SuppressWarnings("unchecked")
    private Double obtenerTotalPedido(Long pedidoId) {
        try {
            Map<String, Object> pedido = webClientBuilder.build()
                    .get()
                    .uri(pedidoServiceUrl + "/pedidos/" + pedidoId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (pedido == null || pedido.get("total") == null) return null;
            return Double.valueOf(pedido.get("total").toString());
        } catch (Exception e) {
            log.error("Error al consultar pedido-service para el pedido {}: {}", pedidoId, e.getMessage());
            return null;
        }
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
        log.info("Pago {} eliminado", id);
    }
}
