package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ubi.pt.LojaComercial.entities.Product;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByOldPriceGreaterThan(double price);
    List<Product> findByOldPrice(double price);
}