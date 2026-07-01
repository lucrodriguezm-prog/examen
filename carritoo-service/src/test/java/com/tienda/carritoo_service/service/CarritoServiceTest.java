package com.tienda.carritoo_service.service;

import com.tienda.carritoo_service.model.Carrito;
import com.tienda.carritoo_service.repository.CarritoRepository;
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

/**
 * Test de CarritoService mockeando la llamada remota a producto-service con WebClient.
 * Se usa RETURNS_DEEP_STUBS para simular la cadena fluida: build().get().uri()...
 */
@ExtendWith(MockitoExtension.class)
class CarritoServiceTest {

    @Mock
    private CarritoRepository repository;

    @Mock(answer = Mockito.RETURNS_DEEP_STUBS)
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private CarritoService carritoService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(carritoService, "productoServiceUrl", "http://localhost:8082");
    }

    @Test
    void guardar_ConCantidadMayorAlStock_DeberiaLanzarExcepcion() {
        // Given
        Carrito carrito = new Carrito();
        carrito.setUsuarioId(1L);
        carrito.setProductoId(10L);
        carrito.setCantidad(50); // pide más de lo disponible

        Map<String, Object> productoRemoto = Map.of("id", 10L, "nombre", "Teclado", "stock", 5);

        when(webClientBuilder.build().get().uri("http://localhost:8082/productos/10")
                .retrieve().bodyToMono(Map.class))
                .thenReturn(Mono.just(productoRemoto));

        // When / Then
        assertThrows(RuntimeException.class, () -> carritoService.guardar(carrito));
    }

    @Test
    void guardar_ConCantidadDentroDelStock_DeberiaGuardarCorrectamente() {
        // Given
        Carrito carrito = new Carrito();
        carrito.setUsuarioId(1L);
        carrito.setProductoId(10L);
        carrito.setCantidad(2);

        Map<String, Object> productoRemoto = Map.of("id", 10L, "nombre", "Teclado", "stock", 5);

        when(webClientBuilder.build().get().uri("http://localhost:8082/productos/10")
                .retrieve().bodyToMono(Map.class))
                .thenReturn(Mono.just(productoRemoto));
        when(repository.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Carrito guardado = carritoService.guardar(carrito);

        // Then
        assertEquals(2, guardado.getCantidad());
    }
}
