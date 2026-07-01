package com.tienda.envio_service.service;

import com.tienda.envio_service.model.Envio;
import com.tienda.envio_service.repository.EnvioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioServiceTest {

    @Mock
    private EnvioRepository repository;

    @InjectMocks
    private EnvioService envioService;

    @Test
    void buscarPorId_CuandoNoExiste_DeberiaLanzarExcepcion() {
        // Given
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(java.util.NoSuchElementException.class, () -> envioService.buscarPorId(99L));
    }

    @Test
    void actualizarEstado_AEntregado_DeberiaSetearFechaEntrega() {
        // Given
        Envio envio = new Envio();
        envio.setId(1L);
        envio.setPedidoId(10L);
        envio.setDireccion("Av. Siempre Viva 123");
        envio.setEstado(Envio.EstadoEnvio.EN_TRANSITO);

        when(repository.findById(1L)).thenReturn(Optional.of(envio));
        when(repository.save(org.mockito.ArgumentMatchers.any(Envio.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Envio actualizado = envioService.actualizarEstado(1L, Envio.EstadoEnvio.ENTREGADO);

        // Then
        assertEquals(Envio.EstadoEnvio.ENTREGADO, actualizado.getEstado());
        assertNotNull(actualizado.getFechaEntrega(), "La fecha de entrega debe quedar registrada");
    }
}
