package com.ubi.pt.LojaComercial.controllers;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import com.ubi.pt.LojaComercial.repositories.ProductRepository;
import java.math.BigDecimal;

@Controller
public class MainController {

    private final ProductRepository productRepository;
    public MainController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/index")
    public String showIndex(Model model) {
        model.addAttribute("activePage", "home");
        return "index";
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    //other pages
    @GetMapping("/fleet")
    public String shopPage(Model model) {
        model.addAttribute("activePage", "shop");
        model.addAttribute("products", productRepository.findByActiveTrueAndOldPrice(BigDecimal.ZERO));
        return "fleet";
    }

    @GetMapping("/offers")
    public String offersPage(Model model) {
        model.addAttribute("activePage", "offers");
        model.addAttribute("products", productRepository.findByActiveTrueAndOldPriceGreaterThan(BigDecimal.ZERO));
        return "offers";
    }

    @GetMapping("/about-us")
    public String aboutUsPage(Model model) {
        model.addAttribute("activePage", "about-us");
        return "about-us";
    }

    @GetMapping("/contact")
    public String contactPage(Model model) {
        model.addAttribute("activePage", "contact");
        return "contact";
    }

    @GetMapping("/team")
    public String teamPage(Model model) {
        model.addAttribute("activePage", "team");
        return "team";
    }

    @GetMapping("/terms")
    public String termsPage(Model model) {
        model.addAttribute("activePage", "terms");
        return "terms";
    }

    @GetMapping("/profile")
    public String profilePage(Model model) {
        model.addAttribute("activePage", "profile");
        return "profile";
    }

    @GetMapping("/shoppingcart")
    public String shoppingcartPage(Model model) {
        model.addAttribute("activePage", "shoppingcart");
        return "shoppingcart";
    }
}