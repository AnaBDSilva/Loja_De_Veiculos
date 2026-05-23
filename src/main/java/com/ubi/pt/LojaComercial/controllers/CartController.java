package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.services.CartService;

import org.springframework.security.core.context.SecurityContextHolder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.entities.ShoppingCart;
import com.ubi.pt.LojaComercial.entities.CartItem;

import java.util.Map;
import java.math.BigDecimal;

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

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteItemFromCart(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        Long prodId = Long.valueOf(payload.get("productId").toString());
        Integer quantity = Integer.valueOf(payload.get("quantity").toString());

        cartService.deleteProductFromCart(prodId, quantity);

        response.put("success", true);
        response.put("message", "Product deleted from the cart!");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/items")
    public ResponseEntity<?> getCurrentCart() {
        //buscar o email user logado
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        
        //buscar o resto das info do user
        User user = cartService.getAuthenticatedUser(email);
        ShoppingCart cart = user.getShoppingCart();

        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> itemsList = new ArrayList<>();
        
        BigDecimal totalCartPrice = BigDecimal.ZERO;
        int totalItemsCount = 0;

        //se o carro existir, ir a cada item e retornar as informacoes sobre eles
        if (cart != null) {
            for (CartItem item : cart.getCartItems()) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("id", item.getId());
                itemMap.put("quantity", item.getQuantity());
                
                Map<String, Object> prodMap = new HashMap<>();
                prodMap.put("id", item.getProduct().getId());
                prodMap.put("name", item.getProduct().getName());
                prodMap.put("price", item.getProduct().getPrice());
                
                itemMap.put("product", prodMap);
                
                BigDecimal subtotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                itemMap.put("totalPrice", subtotal);
                
                totalCartPrice = totalCartPrice.add(subtotal);
                totalItemsCount += item.getQuantity();
                
                itemsList.add(itemMap);
            }
        }

        response.put("items", itemsList);
        response.put("totalCartPrice", totalCartPrice);
        response.put("totalItemsCount", totalItemsCount);

        return ResponseEntity.ok(response);
    }

}
