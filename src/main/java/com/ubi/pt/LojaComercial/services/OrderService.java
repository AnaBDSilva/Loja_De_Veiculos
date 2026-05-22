package com.ubi.pt.LojaComercial.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ubi.pt.LojaComercial.entities.ShoppingCart;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.entities.Order;
import com.ubi.pt.LojaComercial.repositories.OrderRepository;

import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.math.BigDecimal;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    @Autowired
    private CartService cartService;
    
    public OrderService(OrderRepository orderRepository){
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrderFromCart(ShoppingCart cart, User user, Map<String, String> payload, BigDecimal grandTotal, LocalDateTime date){
        //criar a venda
        Order order = new Order();
        order.setUser(user);
        order.setShoppingCart(cart);
        order.setTotal(grandTotal);
        order.setTimestamp(date);

        Order savedOrder = orderRepository.save(order);

        cartService.clearCart(cart.getId(), user.getEmail());

        return savedOrder;
    }

    public void saveOrder(Order order){
        orderRepository.save(order);
    }
}
