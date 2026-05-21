package com.ubi.pt.LojaComercial.repositories;

import java.math.*;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ubi.pt.LojaComercial.entities.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{

    @Query("SELECT SUM(o.total) FROM Order o WHERE o.timestamp >= ?1")
    BigDecimal calculateTotalRevenue(LocalDateTime startDate);

    @Query(value = "SELECT u.username FROM users u " + "JOIN orders o ON u.user_id = o.user_id "+
                    "GROUP BY u.user_id, u.username " + "ORDER BY SUM(o.total) DESC LIMIT 1",
                    nativeQuery = true)
    String findBestClientUsername();
    
}
