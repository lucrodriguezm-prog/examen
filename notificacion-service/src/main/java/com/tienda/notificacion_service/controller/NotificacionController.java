package com.tienda.notificacion_service.controller;

import com.tienda.notificacion_service.model.Notificacion;
import com.tienda.notificacion_service.service.NotificacionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService service;

    @GetMapping
    public ResponseEntity<List<Notificacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notificacion> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/destinatario/{destinatario}")
    public ResponseEntity<List<Notificacion>> buscarPorDestinatario(@PathVariable String destinatario) {
        return ResponseEntity.ok(service.buscarPorDestinatario(destinatario));
    }

    @PostMapping
    public ResponseEntity<Notificacion> registrar(@Valid @RequestBody Notificacion notificacion) {
        Notificacion creada = service.registrar(notificacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<Notificacion> marcarComoLeida(@PathVariable Long id) {
        return ResponseEntity.ok(service.marcarComoLeida(id));
    }
}
