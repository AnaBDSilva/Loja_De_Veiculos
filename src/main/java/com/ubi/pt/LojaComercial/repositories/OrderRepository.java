package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ubi.pt.LojaComercial.entities.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{
    
}
