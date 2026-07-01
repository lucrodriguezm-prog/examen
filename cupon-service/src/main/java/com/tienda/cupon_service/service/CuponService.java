package com.tienda.cupon_service.service;

import com.tienda.cupon_service.model.Cupon;
import com.tienda.cupon_service.repository.CuponRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CuponService {

    private static final Logger log = LoggerFactory.getLogger(CuponService.class);

    @Autowired
    private CuponRepository repository;

    public List<Cupon> listar() {
        return repository.findAll();
    }

    public Cupon buscarPorCodigo(String codigo) {
        return repository.findByCodigo(codigo.toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Cupón no encontrado con código: " + codigo));
    }

    // Regla de negocio: código único + fecha de expiración no puede ser pasada
    public Cupon crear(Cupon cupon) {
        if (repository.findByCodigo(cupon.getCodigo().toUpperCase()).isPresent()) {
            log.warn("Intento de crear cupón con código duplicado: {}", cupon.getCodigo());
            throw new RuntimeException("Ya existe un cupón con el código: " + cupon.getCodigo());
        }

        if (cupon.getFechaExpiracion().isBefore(LocalDate.now())) {
            throw new RuntimeException("La fecha de expiración no puede ser anterior a hoy.");
        }

        cupon.setCodigo(cupon.getCodigo().toUpperCase());
        Cupon guardado = repository.save(cupon);
        log.info("Cupón creado: {}", guardado.getCodigo());
        return guardado;
    }

    // Regla de negocio central: validar y aplicar el cupón
    // - debe estar activo
    // - no debe estar expirado
    // - no debe haber superado el número máximo de usos
    public Cupon aplicar(String codigo) {
        Cupon cupon = buscarPorCodigo(codigo);

        if (!cupon.isActivo()) {
            throw new RuntimeException("El cupón " + codigo + " está inactivo.");
        }

        if (cupon.getFechaExpiracion().isBefore(LocalDate.now())) {
            throw new RuntimeException("El cupón " + codigo + " ha expirado.");
        }

        if (cupon.getUsosActuales() >= cupon.getUsosMaximos()) {
            throw new RuntimeException("El cupón " + codigo + " ha alcanzado su límite de usos.");
        }

        cupon.setUsosActuales(cupon.getUsosActuales() + 1);
        Cupon actualizado = repository.save(cupon);
        log.info("Cupón {} aplicado. Usos: {}/{}", codigo, actualizado.getUsosActuales(), actualizado.getUsosMaximos());
        return actualizado;
    }

    // Calcula el descuento resultante sobre un monto dado
    public double calcularDescuento(String codigo, double montoOriginal) {
        Cupon cupon = buscarPorCodigo(codigo);

        if (cupon.getTipoDescuento() == Cupon.TipoDescuento.PORCENTAJE) {
            return montoOriginal * (cupon.getValor() / 100.0);
        } else {
            return Math.min(cupon.getValor(), montoOriginal);
        }
    }
}
