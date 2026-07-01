package com.tienda.pedido_service.service;

import com.tienda.pedido_service.model.Pedido;
import com.tienda.pedido_service.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repository;

    @Mock(answer = Mockito.RETURNS_DEEP_STUBS)
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(pedidoService, "usuarioServiceUrl", "http://localhost:8081");
    }

    @Test
    void guardar_ConUsuarioInexistente_DeberiaLanzarExcepcion() {
        // Given
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(99L);
        pedido.setTotal(1000.0);
        pedido.setEstado("PENDIENTE");

        when(webClientBuilder.build().get().uri("http://localhost:8081/usuarios/99")
                .retrieve().bodyToMono(Object.class))
                .thenReturn(Mono.error(new RuntimeException("404 Not Found")));

        // When / Then
        assertThrows(RuntimeException.class, () -> pedidoService.guardar(pedido));
    }

    @Test
    void guardar_ConUsuarioExistente_DeberiaGuardarPedido() {
        // Given
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(1L);
        pedido.setTotal(1000.0);
        pedido.setEstado("PENDIENTE");

        when(webClientBuilder.build().get().uri("http://localhost:8081/usuarios/1")
                .retrieve().bodyToMono(Object.class))
                .thenReturn(Mono.just(new Object()));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Pedido guardado = pedidoService.guardar(pedido);

        // Then
        assertEquals("PENDIENTE", guardado.getEstado());
    }
}
