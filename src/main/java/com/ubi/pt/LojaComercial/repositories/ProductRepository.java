package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ubi.pt.LojaComercial.entities.Product;
import java.util.List;
import java.math.BigDecimal;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrueAndOldPriceGreaterThan(BigDecimal price);
    List<Product> findByActiveTrueAndOldPrice(BigDecimal price);
    List<Product> findByActiveTrue();
}