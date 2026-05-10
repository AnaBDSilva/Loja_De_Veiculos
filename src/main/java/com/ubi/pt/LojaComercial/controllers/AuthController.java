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

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map; 

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;

    public AuthController(AuthenticationManager authenticationManager, JwtConfig jwtConfig) {
        this.authenticationManager = authenticationManager;
        this.jwtConfig = jwtConfig;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login"; 
    }

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );

            System.out.println("hi i got here");

            if (authentication.isAuthenticated()) {
                String token = jwtConfig.generateToken(authRequest.getUsername());

                ResponseCookie jwtCookie = ResponseCookie.from("jwt_token", token)
                        .httpOnly(true)    
                        .secure(false)      
                        .path("/")        
                        .maxAge(jwtConfig.getExpirationTime() / 1000) 
                        .sameSite("Strict")
                        .build();

                System.out.println("hi i got here22");

                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                        .body(Map.of(
                            "success", true, 
                            "message", "Login efetuado com sucesso!"
                        ));
                }else{
                    return ResponseEntity.status(401).body(Map.of("message", "Erro: "));
                }
                
            }catch(Exception e){
                    System.out.println("ERRO NA AUTENTICAÇÃO: " + e.getMessage());
                    return ResponseEntity.status(401).body(Map.of("message", "Erro: " + e.getMessage()));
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
                .body("Logout efetuado!");
    }
}