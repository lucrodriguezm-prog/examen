package com.tienda.carritoo_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tienda.carritoo_service.model.Carrito;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {
}
