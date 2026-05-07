package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.config.JwtConfig;
import com.ubi.pt.LojaComercial.dto.AuthRequest; 
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.Map; 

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
}