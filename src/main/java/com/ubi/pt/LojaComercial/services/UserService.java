package com.ubi.pt.LojaComercial.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.ubi.pt.LojaComercial.dto.RegisterRequest;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;

    }

    public User registarUser(RegisterRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("The email is already being used!");
        }

        if (repository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("That username is already in use!");
        }

        User novoUser = new User();
        novoUser.setUsername(request.getUsername());
        novoUser.setEmail(request.getEmail());

        novoUser.setPassword(passwordEncoder.encode(request.getPassword()));

        return repository.save(novoUser);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        com.ubi.pt.LojaComercial.entities.User user = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles("USER") 
                .build();
    }
}