package com.ubi.pt.LojaComercial.controllers;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository;


@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository repository;

    public UserController(UserRepository repository){
        this.repository = repository;
    }

    @PostMapping
    public User addUser(@RequestBody User user) {
        return repository.save(user);
    }
    
    @GetMapping
    public List<User> getAllUsers() {
        return repository.findAll();
    }
}
