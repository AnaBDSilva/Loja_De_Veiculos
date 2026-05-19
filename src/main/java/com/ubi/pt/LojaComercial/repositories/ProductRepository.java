package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ubi.pt.LojaComercial.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}