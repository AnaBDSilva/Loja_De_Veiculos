package com.ubi.pt.LojaComercial.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
@Controller
public class MainController {

    @GetMapping("/index")
    public String showIndex() {
        return "index"; 
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    @GetMapping("/fleet")
    public String shopPage() {
        return "fleet"; 
    }

    @GetMapping("/offers")
    public String offersPage() {
        return "offers"; 
    }
    
    @GetMapping("/about-us")
    public String aboutUsPage() {
        return "about-us"; 
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "contact"; 
    }

    @GetMapping("/team")
    public String teamPage() {
        return "team"; 
    }

    @GetMapping("/terms")
    public String termsPage() {
        return "terms"; 
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile"; 
    }
}