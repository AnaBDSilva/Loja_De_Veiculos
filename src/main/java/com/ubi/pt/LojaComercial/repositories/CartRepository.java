package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ubi.pt.LojaComercial.entities.ShoppingCart;

public interface CartRepository extends JpaRepository<ShoppingCart, Long>{
    
}
