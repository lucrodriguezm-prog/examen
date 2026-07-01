package com.tienda.pedido_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tienda.pedido_service.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}