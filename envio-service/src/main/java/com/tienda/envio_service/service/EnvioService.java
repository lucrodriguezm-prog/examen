package com.tienda.envio_service.service;

import com.tienda.envio_service.model.Envio;
import com.tienda.envio_service.repository.EnvioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class EnvioService {

    private static final Logger log = LoggerFactory.getLogger(EnvioService.class);

    @Autowired
    private EnvioRepository repository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${pagos.service.url}")
    private String pagosServiceUrl;

    public List<Envio> listar() {
        return repository.findAll();
    }

    public Envio buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Envío no encontrado con id: " + id));
    }

    // Regla de negocio: solo se puede crear un envío si el pedido tiene un pago APROBADO
    public Envio crearEnvio(Envio envio) {
        boolean pagoAprobado = tienePagoAprobado(envio.getPedidoId());

        if (!pagoAprobado) {
            log.warn("Intento de crear envío para pedido {} sin pago aprobado", envio.getPedidoId());
            throw new RuntimeException(
                    "No se puede generar el envío: el pedido " + envio.getPedidoId()
                            + " no tiene un pago aprobado.");
        }

        Envio guardado = repository.save(envio);
        log.info("Envío creado para pedido {}: id={}", guardado.getPedidoId(), guardado.getId());
        return guardado;
    }

    @SuppressWarnings("unchecked")
    private boolean tienePagoAprobado(Long pedidoId) {
        try {
            List<Map<String, Object>> pagos = webClientBuilder.build()
                    .get()
                    .uri(pagosServiceUrl + "/pagos")
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();

            if (pagos == null) return false;

            return pagos.stream().anyMatch(pago ->
                    pedidoId.equals(Long.valueOf(pago.get("pedidoId").toString()))
                            && "APROBADO".equalsIgnoreCase(String.valueOf(pago.get("estadoPago")))
            );
        } catch (Exception e) {
            log.error("Error al consultar pagos-service para el pedido {}: {}", pedidoId, e.getMessage());
            throw new RuntimeException("No se pudo validar el estado del pago del pedido " + pedidoId
                    + ". Intenta nuevamente más tarde.");
        }
    }

    public Envio actualizarEstado(Long id, Envio.EstadoEnvio nuevoEstado) {
        Envio envio = buscarPorId(id);
        envio.setEstado(nuevoEstado);

        if (nuevoEstado == Envio.EstadoEnvio.ENTREGADO) {
            envio.setFechaEntrega(java.time.LocalDateTime.now());
        }

        Envio actualizado = repository.save(envio);
        log.info("Envío {} actualizado a estado {}", id, nuevoEstado);
        return actualizado;
    }
}
