package com.tienda.cupon_service.service;

import com.tienda.cupon_service.model.Cupon;
import com.tienda.cupon_service.repository.CuponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuponServiceTest {

    @Mock
    private CuponRepository repository;

    @InjectMocks
    private CuponService cuponService;

    @Test
    void aplicar_CuponExpirado_DeberiaLanzarExcepcion() {
        // Given
        Cupon cupon = new Cupon();
        cupon.setCodigo("VERANO10");
        cupon.setActivo(true);
        cupon.setFechaExpiracion(LocalDate.now().minusDays(1)); // ya expiró
        cupon.setUsosMaximos(10);
        cupon.setUsosActuales(0);

        when(repository.findByCodigo("VERANO10")).thenReturn(Optional.of(cupon));

        // When / Then
        assertThrows(RuntimeException.class, () -> cuponService.aplicar("VERANO10"));
    }

    @Test
    void aplicar_CuponConUsosAgotados_DeberiaLanzarExcepcion() {
        // Given
        Cupon cupon = new Cupon();
        cupon.setCodigo("BLACKFRIDAY");
        cupon.setActivo(true);
        cupon.setFechaExpiracion(LocalDate.now().plusDays(5));
        cupon.setUsosMaximos(3);
        cupon.setUsosActuales(3); // ya se usó el máximo

        when(repository.findByCodigo("BLACKFRIDAY")).thenReturn(Optional.of(cupon));

        // When / Then
        assertThrows(RuntimeException.class, () -> cuponService.aplicar("BLACKFRIDAY"));
    }

    @Test
    void aplicar_CuponValido_DeberiaIncrementarUsos() {
        // Given
        Cupon cupon = new Cupon();
        cupon.setCodigo("BIENVENIDA");
        cupon.setActivo(true);
        cupon.setFechaExpiracion(LocalDate.now().plusDays(30));
        cupon.setUsosMaximos(100);
        cupon.setUsosActuales(5);

        when(repository.findByCodigo("BIENVENIDA")).thenReturn(Optional.of(cupon));
        when(repository.save(any(Cupon.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Cupon resultado = cuponService.aplicar("BIENVENIDA");

        // Then
        assertEquals(6, resultado.getUsosActuales());
    }

    @Test
    void calcularDescuento_TipoPorcentaje_DeberiaCalcularCorrectamente() {
        // Given
        Cupon cupon = new Cupon();
        cupon.setCodigo("DESC20");
        cupon.setTipoDescuento(Cupon.TipoDescuento.PORCENTAJE);
        cupon.setValor(20.0); // 20%

        when(repository.findByCodigo("DESC20")).thenReturn(Optional.of(cupon));

        // When
        double descuento = cuponService.calcularDescuento("DESC20", 1000.0);

        // Then
        assertEquals(200.0, descuento, 0.01);
    }
}
