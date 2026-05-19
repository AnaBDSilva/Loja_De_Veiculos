package com.ubi.pt.LojaComercial.repositories;

import com.ubi.pt.LojaComercial.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // JpaRepository já fornece métodos básicos como findAll(), findById(), save(), deleteById(), etc.
}