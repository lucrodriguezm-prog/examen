package com.tienda.cupon_service.controller;

import com.tienda.cupon_service.model.Cupon;
import com.tienda.cupon_service.service.CuponService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cupones")
public class CuponController {

    @Autowired
    private CuponService service;

    @GetMapping
    public ResponseEntity<List<Cupon>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<Cupon> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PostMapping
    public ResponseEntity<Cupon> crear(@Valid @RequestBody Cupon cupon) {
        Cupon creado = service.crear(cupon);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/aplicar/{codigo}")
    public ResponseEntity<Cupon> aplicar(@PathVariable String codigo) {
        return ResponseEntity.ok(service.aplicar(codigo));
    }

    @GetMapping("/descuento/{codigo}")
    public ResponseEntity<Double> calcularDescuento(@PathVariable String codigo, @RequestParam double monto) {
        return ResponseEntity.ok(service.calcularDescuento(codigo, monto));
    }
}
