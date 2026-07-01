package com.tienda.notificacion_service.service;

import com.tienda.notificacion_service.model.Notificacion;
import com.tienda.notificacion_service.repository.NotificacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    // Regla de negocio: solo se aceptan eventos conocidos del dominio de la tienda
    private static final Set<String> EVENTOS_PERMITIDOS = Set.of(
            "PEDIDO_CONFIRMADO", "PAGO_APROBADO", "PAGO_RECHAZADO",
            "ENVIO_CREADO", "ENVIO_ENTREGADO", "STOCK_BAJO"
    );

    @Autowired
    private NotificacionRepository repository;

    public List<Notificacion> listar() {
        return repository.findAll();
    }

    public Notificacion buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Notificación no encontrada con id: " + id));
    }

    public List<Notificacion> buscarPorDestinatario(String destinatario) {
        return repository.findByDestinatario(destinatario);
    }

    public Notificacion registrar(Notificacion notificacion) {
        // Regla de negocio: validar que el evento sea uno de los permitidos
        if (!EVENTOS_PERMITIDOS.contains(notificacion.getEvento().toUpperCase())) {
            log.warn("Intento de registrar notificación con evento no permitido: {}", notificacion.getEvento());
            throw new RuntimeException("El evento '" + notificacion.getEvento()
                    + "' no es válido. Eventos permitidos: " + EVENTOS_PERMITIDOS);
        }

        notificacion.setEvento(notificacion.getEvento().toUpperCase());
        Notificacion guardada = repository.save(notificacion);
        log.info("Notificación registrada para {} - evento: {}", guardada.getDestinatario(), guardada.getEvento());
        return guardada;
    }

    public Notificacion marcarComoLeida(Long id) {
        Notificacion notificacion = buscarPorId(id);
        notificacion.setLeida(true);
        Notificacion actualizada = repository.save(notificacion);
        log.info("Notificación {} marcada como leída", id);
        return actualizada;
    }
}
