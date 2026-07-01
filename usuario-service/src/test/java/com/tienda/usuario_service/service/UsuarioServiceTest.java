package com.tienda.usuario_service.service;

import com.tienda.usuario_service.model.Usuario;
import com.tienda.usuario_service.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void guardar_ConEmailYaRegistrado_DeberiaLanzarExcepcion() {
        // Given
        Usuario existente = new Usuario();
        existente.setId(1L);
        existente.setEmail("juan@correo.com");
        existente.setNombre("Juan");
        existente.setPassword("1234");

        Usuario nuevo = new Usuario();
        nuevo.setEmail("juan@correo.com"); // mismo email
        nuevo.setNombre("Juan Otro");
        nuevo.setPassword("5678");

        when(repository.findAll()).thenReturn(List.of(existente));

        // When / Then
        assertThrows(RuntimeException.class, () -> usuarioService.guardar(nuevo));
    }
}
