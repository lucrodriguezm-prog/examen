package com.tienda.usuario_service.service;

import com.tienda.usuario_service.model.Usuario;
import com.tienda.usuario_service.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    @Autowired
    private UsuarioRepository repository;

    public List<Usuario> listar() {
        return repository.findAll();
    }

    // Regla de negocio: no se permite registrar dos usuarios con el mismo email
    public Usuario guardar(Usuario usuario) {
        Optional<Usuario> existente = repository.findAll().stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(usuario.getEmail())
                        && (usuario.getId() == null || !u.getId().equals(usuario.getId())))
                .findFirst();

        if (existente.isPresent()) {
            log.warn("Intento de registrar usuario con email ya existente: {}", usuario.getEmail());
            throw new RuntimeException("Ya existe un usuario registrado con el email: " + usuario.getEmail());
        }

        Usuario guardado = repository.save(usuario);
        log.info("Usuario guardado con id {}", guardado.getId());
        return guardado;
    }

    public Optional<Usuario> buscar(Long id) {
        return repository.findById(id);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
        log.info("Usuario {} eliminado", id);
    }
}
