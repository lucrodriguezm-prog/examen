package com.tienda.pedido_service.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tienda.pedido_service.model.Pedido;
import com.tienda.pedido_service.repository.PedidoRepository;

@Service
public class PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoService.class);

    @Autowired
    private PedidoRepository repository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Value("${usuario.service.url:http://localhost:8081}")
    private String usuarioServiceUrl;

    public List<Pedido> listar() {
        return repository.findAll();
    }

    public Optional<Pedido> buscar(Long id) {
        return repository.findById(id);
    }

    // Regla de negocio: no se puede crear un pedido si el usuario no existe.
    // A diferencia de la versión original, aquí SÍ se valida el resultado
    // de la llamada remota en lugar de ignorarlo con un catch vacío.
    public Pedido guardar(Pedido pedido) {
        if (pedido.getUsuarioId() != null) {
            boolean usuarioExiste = validarUsuarioExiste(pedido.getUsuarioId());
            if (!usuarioExiste) {
                log.warn("Intento de crear pedido para un usuario inexistente: {}", pedido.getUsuarioId());
                throw new RuntimeException("El usuario con id " + pedido.getUsuarioId() + " no existe.");
            }
        }

        Pedido guardado = repository.save(pedido);
        log.info("Pedido guardado: id={}, usuario={}, total={}",
                guardado.getId(), guardado.getUsuarioId(), guardado.getTotal());
        return guardado;
    }

    private boolean validarUsuarioExiste(Long usuarioId) {
        try {
            Object usuario = webClientBuilder.build()
                    .get()
                    .uri(usuarioServiceUrl + "/usuarios/" + usuarioId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();
            return usuario != null;
        } catch (Exception e) {
            log.error("Error al consultar usuario-service para el usuario {}: {}", usuarioId, e.getMessage());
            return false;
        }
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
        log.info("Pedido {} eliminado", id);
    }
}
