package com.ubi.pt.LojaComercial.controllers;

import com.ubi.pt.LojaComercial.config.JwtConfig;
import com.ubi.pt.LojaComercial.dto.AuthRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import com.ubi.pt.LojaComercial.dto.RegisterRequest;
import com.ubi.pt.LojaComercial.services.EmailService;
import com.ubi.pt.LojaComercial.services.UserService;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.entities.Order;

import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;
    private final UserService userService;
    private final EmailService emailService;

    public AuthController(AuthenticationManager authenticationManager, JwtConfig jwtConfig, UserService userService,
            EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.jwtConfig = jwtConfig;
        this.userService = userService;
        this.emailService = emailService;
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
                        .maxAge((authRequest.getRememberMe() ? jwtConfig.getExpTimeRem() : jwtConfig.getExpTimeNor())
                                / 1000)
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

    @GetMapping("/profile")
    public ResponseEntity<?> getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userService.obterPerfilComCompras(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());

        List<Map<String, Object>> ordersToShow = user.getOrders().stream().map(order -> {
            Map<String, Object> orderMap = new HashMap<>();

            //formatar antes de por para ficar mais elegante
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String dataFormatada = order.getTimestamp().format(formatter);
            orderMap.put("date", dataFormatada);
            orderMap.put("price", order.getTotal());

            int totalItens = order.getShoppingCart().getTotalItemsCount();

            orderMap.put("totalItems", totalItens);

            return orderMap;
        }).toList();

        response.put("orders", ordersToShow);

        return ResponseEntity.ok(response);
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

    @PostMapping("/deactivate")
    public ResponseEntity<?> deactivateUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        userService.deactivarUser(email);

        ResponseCookie cookie = ResponseCookie.from("jwt_token", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .build();

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body("Account deactivation was successful");
    }

    @PostMapping("/send-reset-email")
    @ResponseBody
    public ResponseEntity<?> sendResetPasswordEmail(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String email = payload.get("Email");

        try {
            String token = userService.criarTokenRecuperacao(email);

            if (token != null) {
                String resetLink = "http://localhost:8080/auth/reset-password?token=" + token;

                emailService.sentResetPasswordEmail(email, resetLink);
            }

            response.put("success", true);
            response.put("message", "If the email is registered, it will receive a reset link.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Internal error sending the email.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage() {
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();

        String token = payload.get("token");
        String novaPassword = payload.get("novaPassword");

        // Chama o método do teu UserService que valida o tempo e altera a pass na BD
        boolean sucesso = userService.redefinirPassword(token, novaPassword);

        if (sucesso) {
            response.put("success", true);
            response.put("message", "Password atualizada com sucesso!");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "O link de recuperação é inválido ou já expirou.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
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
                    "message", "User registered successfully!"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()));
        }
    }

}