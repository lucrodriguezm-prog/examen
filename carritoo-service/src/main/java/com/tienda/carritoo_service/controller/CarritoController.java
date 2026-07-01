package com.tienda.carritoo_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tienda.carritoo_service.model.Carrito;
import com.tienda.carritoo_service.service.CarritoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/carritos")
public class CarritoController {

    @Autowired
    private CarritoService service;

    @GetMapping
    public List<Carrito> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Carrito> buscar(@PathVariable Long id) {
        return service.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Carrito> guardar(@Valid @RequestBody Carrito carrito) {
        return ResponseEntity.ok(service.guardar(carrito));
    }
    @PutMapping("/{id}")
    public ResponseEntity<Carrito> actualizar(@PathVariable Long id, @Valid @RequestBody Carrito carrito) {
        return service.buscar(id).map(c -> {
        c.setUsuarioId(carrito.getUsuarioId());
        c.setProductoId(carrito.getProductoId());
        c.setCantidad(carrito.getCantidad());
        return ResponseEntity.ok(service.guardar(c));
    }).orElse(ResponseEntity.notFound().build());
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
