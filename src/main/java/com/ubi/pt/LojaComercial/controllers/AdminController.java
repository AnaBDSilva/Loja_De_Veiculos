package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.repositories.ProductRepository;
import com.ubi.pt.LojaComercial.services.UserService;
import com.ubi.pt.LojaComercial.entities.Product;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import java.util.Map;

@Controller
public class AdminController {

    private final ProductRepository productRepository;
    private final UserService userService; 

    public AdminController(ProductRepository productRepository, UserService userService) {
        this.productRepository = productRepository;
        this.userService = userService;
    }

    @GetMapping("/admin/stock")
    public String viewStock(Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("products", productRepository.findByActiveTrue());
        return "products";
    }

    @PostMapping("/admin/stock/update")
    public String updateStock(@RequestParam Long productId, @RequestParam int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        product.setQuantity(quantity);
        productRepository.save(product);
        return "redirect:/admin/stock";
    }

    @PostMapping("/admin/stock/deactivate")
    public String deactivateProduct(@RequestParam Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        product.setActive(false);
        productRepository.save(product);
        return "redirect:/admin/stock";
    }

    @GetMapping("/admin/stock/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "add";
    }

    @PostMapping("/admin/stock/add")
    public String addProduct(@ModelAttribute Product product, @RequestParam("imageFile") MultipartFile imageFile)
            throws IOException {
        // Guardar a imagem
        String uploadDir = "src/main/resources/static/images/";

        String fileName = imageFile.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, fileName);
        Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        product.setImageUrl("/images/" + fileName);
        // Definir o produto como ativo
        product.setActive(true);
        productRepository.save(product);
        return "redirect:/admin/stock";
    }

    @GetMapping("/admin/users")
    public String viewUsersDashboard(Model model) {
        model.addAttribute("activePage", "users");
        return "dashboard";
    }

    @PostMapping("/admin/users/deactivate")
    @ResponseBody
    public ResponseEntity<?> deactivateUserByEmail(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        try {
            userService.deactivarUser(email);
            return ResponseEntity.ok().body(Map.of("success", true, "message", "User deactivated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}