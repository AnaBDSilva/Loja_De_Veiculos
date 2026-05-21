package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.repositories.ProductRepository;
import com.ubi.pt.LojaComercial.entities.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    private final ProductRepository productRepository;

    public AdminController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/admin/stock")
    public String viewStock(Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("products", productRepository.findByActiveTrue());
        return "products";
    }

    @PostMapping("/admin/stock/update")
    public String updateStock(@RequestParam Long productId, @RequestParam int quantity) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        product.setQuantity(quantity);
        productRepository.save(product);
        return "redirect:/admin/stock";
    }

    @PostMapping("/admin/stock/deactivate")
    public String deactivateProduct(@RequestParam Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        product.setActive(false);
        productRepository.save(product);
        return "redirect:/admin/stock";
    }
}