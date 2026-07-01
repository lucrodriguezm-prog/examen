package com.tienda.producto_service.service;

import com.tienda.producto_service.model.Producto;
import com.tienda.producto_service.repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void reducirStock_ConStockSuficiente_DeberiaReducirCorrectamente() {
        // Given
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Mouse");
        producto.setPrecio(15990.0);
        producto.setStock(20);

        when(repository.findById(1L)).thenReturn(Optional.of(producto));
        when(repository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Producto actualizado = productoService.reducirStock(1L, 5);

        // Then
        assertEquals(15, actualizado.getStock());
    }

    @Test
    void reducirStock_SinStockSuficiente_DeberiaLanzarExcepcion() {
        // Given
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Mouse");
        producto.setPrecio(15990.0);
        producto.setStock(3);

        when(repository.findById(1L)).thenReturn(Optional.of(producto));

        // When / Then
        assertThrows(RuntimeException.class, () -> productoService.reducirStock(1L, 10));
    }
}
