package com.tienda.resena_service.service;

import com.tienda.resena_service.model.Resena;
import com.tienda.resena_service.repository.ResenaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResenaServiceTest {

    @Mock
    private ResenaRepository repository;

    @InjectMocks
    private ResenaService resenaService;

    @Test
    void crear_ConUsuarioQueYaReseñoElProducto_DeberiaLanzarExcepcion() {
        // Given
        Resena nueva = new Resena();
        nueva.setProductoId(1L);
        nueva.setUsuarioId(10L);
        nueva.setCalificacion(5);

        Resena existente = new Resena();
        existente.setProductoId(1L);
        existente.setUsuarioId(10L);

        when(repository.findByProductoIdAndUsuarioId(1L, 10L)).thenReturn(Optional.of(existente));

        // When / Then
        assertThrows(RuntimeException.class, () -> resenaService.crear(nueva));
    }

    @Test
    void promedioCalificacion_DeberiaCalcularElPromedioCorrecto() {
        // Given
        Resena r1 = new Resena();
        r1.setCalificacion(4);
        Resena r2 = new Resena();
        r2.setCalificacion(2);

        when(repository.findByProductoId(1L)).thenReturn(List.of(r1, r2));

        // When
        double promedio = resenaService.promedioCalificacion(1L);

        // Then
        assertEquals(3.0, promedio, 0.01);
    }

    @Test
    void promedioCalificacion_SinResenas_DeberiaRetornarCero() {
        // Given
        when(repository.findByProductoId(2L)).thenReturn(List.of());

        // When
        double promedio = resenaService.promedioCalificacion(2L);

        // Then
        assertEquals(0.0, promedio);
    }
}
