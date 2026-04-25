package com.ubi.pt.LojaComercial.services;

import org.springframework.stereotype.Service;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User registarUser(User novoUser) {
        
        if (novoUser.getEmail() == null || !novoUser.getEmail().contains("@")) {
            //throw new IllegalArgumentException("Formato de email inválido.");
        }

        //por o resto da logica depois

        return repository.save(novoUser);
    }
}