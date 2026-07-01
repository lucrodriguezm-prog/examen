package com.tienda.inventario_service.controller;

import com.tienda.inventario_service.model.MovimientoInventario;
import com.tienda.inventario_service.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
public class InventarioController {

    @Autowired
    private InventarioService service;

    @GetMapping
    public ResponseEntity<List<MovimientoInventario>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<MovimientoInventario>> buscarPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(service.buscarPorProducto(productoId));
    }

    @GetMapping("/stock/{productoId}")
    public ResponseEntity<Integer> stockActual(@PathVariable Long productoId) {
        return ResponseEntity.ok(service.calcularStock(productoId));
    }

    @PostMapping
    public ResponseEntity<MovimientoInventario> registrar(@Valid @RequestBody MovimientoInventario movimiento) {
        MovimientoInventario guardado = service.registrarMovimiento(movimiento);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
