package com.tienda.notificacion_service.service;

import com.tienda.notificacion_service.model.Notificacion;
import com.tienda.notificacion_service.repository.NotificacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository repository;

    @InjectMocks
    private NotificacionService notificacionService;

    @Test
    void registrar_ConEventoValido_DeberiaGuardarNotificacion() {
        // Given
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario("cliente@correo.com");
        notificacion.setTipo(Notificacion.TipoNotificacion.EMAIL);
        notificacion.setEvento("pedido_confirmado");
        notificacion.setMensaje("Tu pedido fue confirmado");

        when(repository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Notificacion resultado = notificacionService.registrar(notificacion);

        // Then
        assertEquals("PEDIDO_CONFIRMADO", resultado.getEvento(), "El evento debe normalizarse a mayúsculas");
    }

    @Test
    void registrar_ConEventoNoPermitido_DeberiaLanzarExcepcion() {
        // Given
        Notificacion notificacion = new Notificacion();
        notificacion.setDestinatario("cliente@correo.com");
        notificacion.setTipo(Notificacion.TipoNotificacion.EMAIL);
        notificacion.setEvento("EVENTO_INVENTADO");
        notificacion.setMensaje("Mensaje de prueba");

        // When / Then
        assertThrows(RuntimeException.class, () -> notificacionService.registrar(notificacion));
    }

    @Test
    void marcarComoLeida_DeberiaCambiarElEstado() {
        // Given
        Notificacion notificacion = new Notificacion();
        notificacion.setId(1L);
        notificacion.setLeida(false);

        when(repository.findById(1L)).thenReturn(Optional.of(notificacion));
        when(repository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Notificacion resultado = notificacionService.marcarComoLeida(1L);

        // Then
        assertTrue(resultado.isLeida());
    }
}
