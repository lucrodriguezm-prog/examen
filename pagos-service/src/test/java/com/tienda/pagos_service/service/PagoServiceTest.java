package com.tienda.pagos_service.service;

import com.tienda.pagos_service.model.Pago;
import com.tienda.pagos_service.repository.PagoRepository;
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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository repository;

    @Mock(answer = Mockito.RETURNS_DEEP_STUBS)
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private PagoService pagoService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(pagoService, "pedidoServiceUrl", "http://localhost:8085");
    }

    @Test
    void guardar_ConMontoDistintoAlTotalDelPedido_DeberiaLanzarExcepcion() {
        // Given
        Pago pago = new Pago();
        pago.setPedidoId(7L);
        pago.setMonto(1000.0);
        pago.setEstadoPago("APROBADO");

        Map<String, Object> pedidoRemoto = Map.of("id", 7L, "total", 5000.0);

        when(webClientBuilder.build().get().uri("http://localhost:8085/pedidos/7")
                .retrieve().bodyToMono(Map.class))
                .thenReturn(Mono.just(pedidoRemoto));

        // When / Then
        assertThrows(RuntimeException.class, () -> pagoService.guardar(pago));
    }

    @Test
    void guardar_ConEstadoInvalido_DeberiaLanzarExcepcionAntesDeConsultarPedido() {
        // Given
        Pago pago = new Pago();
        pago.setPedidoId(7L);
        pago.setMonto(1000.0);
        pago.setEstadoPago("EN_PROCESO"); // no es un estado válido

        // When / Then
        assertThrows(RuntimeException.class, () -> pagoService.guardar(pago));
    }

    @Test
    void guardar_ConMontoCorrecto_DeberiaGuardarPago() {
        // Given
        Pago pago = new Pago();
        pago.setPedidoId(7L);
        pago.setMonto(5000.0);
        pago.setEstadoPago("aprobado");

        Map<String, Object> pedidoRemoto = Map.of("id", 7L, "total", 5000.0);

        when(webClientBuilder.build().get().uri("http://localhost:8085/pedidos/7")
                .retrieve().bodyToMono(Map.class))
                .thenReturn(Mono.just(pedidoRemoto));
        when(repository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Pago guardado = pagoService.guardar(pago);

        // Then
        assertEquals("APROBADO", guardado.getEstadoPago());
    }
}
