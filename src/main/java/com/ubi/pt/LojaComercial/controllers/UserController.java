package com.ubi.pt.LojaComercial.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.services.UserService;


@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<User> criarUser(@RequestBody User user) {
        User userGuardado = service.registarUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(userGuardado);
    }
}


