package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.services.CartService;
import java.util.HashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartService cartService;

    CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<?> addItemToCart(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        Long prodId = Long.valueOf(payload.get("productId").toString());
        Integer quantity = Integer.valueOf(payload.get("quantity").toString());

        cartService.addProductToCart(prodId, quantity);

        response.put("success", true);
        response.put("message", "Product added to the cart!");
        return ResponseEntity.ok(response);
    }

}
