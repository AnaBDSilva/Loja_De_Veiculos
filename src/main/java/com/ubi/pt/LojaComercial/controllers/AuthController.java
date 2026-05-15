package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.config.JwtConfig;
import com.ubi.pt.LojaComercial.dto.AuthRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import com.ubi.pt.LojaComercial.dto.RegisterRequest;
import com.ubi.pt.LojaComercial.services.UserService;

import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;
     private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtConfig jwtConfig, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtConfig = jwtConfig;
        this.userService = userService;

    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));

            if (authentication.isAuthenticated()) {
                String token = jwtConfig.generateToken(authRequest.getUsername(), authRequest.getRememberMe());

                ResponseCookie jwtCookie = ResponseCookie.from("jwt_token", token)
                        .httpOnly(true)
                        .secure(false)
                        .path("/")
                        .maxAge((authRequest.getRememberMe() ? jwtConfig.getExpTimeRem() : jwtConfig.getExpTimeNor()) / 1000)
                        .sameSite("Strict")
                        .build();

                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                        .body(Map.of(
                                "success", true,
                                "message", "Sucessfull login!"));
            } else {
                return ResponseEntity.status(401).body(Map.of("message", ""));
            }

        } catch (Exception e) {
            System.out.println("ERRO NA AUTENTICAÇÃO: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of(
                    "success", false, 
                    "message", "User or password incorrect."));
        }

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("jwt_token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body("Logout successfull!");
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            userService.registarUser(registerRequest);

            return ResponseEntity.ok().body(Map.of(
                "success", true,
                "message", "User registered successfully!"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

}