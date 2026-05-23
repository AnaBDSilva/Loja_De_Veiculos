package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ubi.pt.LojaComercial.entities.Product;
import java.util.List;
import java.math.BigDecimal;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query(value = "SELECT p.name FROM products p " +
                    "JOIN cart_items ci ON p.id = ci.product_id " +
                    "JOIN orders o ON ci.cart_id = o.cart_id " +
                    "GROUP BY p.id, p.name " +
                    "ORDER BY SUM(ci.quantity) DESC LIMIT 1" ,
                    nativeQuery = true)
    String findMostSoldProduct();

    @Query(value = "SELECT p.name FROM products p " +
                    "JOIN cart_items ci ON p.id = ci.product_id " +
                    "JOIN orders o ON ci.cart_id = o.cart_id " +
                    "GROUP BY p.id, p.name " +
                    "ORDER BY SUM(ci.quantity) ASC LIMIT 1" ,
                    nativeQuery = true)
    String findLeastSoldProduct();
    List<Product> findByActiveTrueAndOldPriceGreaterThan(BigDecimal price);
    List<Product> findByActiveTrueAndOldPrice(BigDecimal price);
    List<Product> findByActiveTrue();
}