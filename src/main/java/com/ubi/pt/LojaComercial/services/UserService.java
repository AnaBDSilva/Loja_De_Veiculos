package com.ubi.pt.LojaComercial.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User registarUser(User novoUser) {

        if (novoUser.getEmail() == null || !novoUser.getEmail().contains("@")) {
            // throw new IllegalArgumentException("Formato de email inválido.");
        }

        // por o resto da logica depois

        return repository.save(novoUser);
    }

    public User loginUser(User user) {

        if (user.getEmail() == null || user.getPassword() == null) {
            throw new IllegalArgumentException("Insert both email and password.");
        }

        // por o resto da logica depois

        return repository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        com.ubi.pt.LojaComercial.entities.User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles("USER") 
                .build();
    }
}