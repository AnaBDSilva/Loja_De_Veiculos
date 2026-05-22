package com.ubi.pt.LojaComercial.services;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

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
        novoUser.setActive(true);
        novoUser.setRole("USER");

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
                .roles(user.getRole() != null ? user.getRole() : "USER")
                .disabled(!user.getActive())
                .build();
    }

    public String criarTokenRecuperacao(String email) {
        // porcurar se o utilizador existe e so se existir fazer algo
        Optional<User> userFound = repository.findByEmail(email);

        if (userFound.isPresent()) {
            User user = userFound.get();

            // gerar token aleatorio
            String token = UUID.randomUUID().toString();

            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(60));

            repository.save(user);
            return token;
        }

        return null;
    }

    public boolean redefinirPassword(String token, String novaPassword) {
        Optional<User> userFound = repository.findByResetToken(token);

        if (userFound.isPresent()) {
            User user = userFound.get();

            // verificar validade do token
            if (user.getResetTokenExpiry().isAfter(LocalDateTime.now())) {

                // encripta a nova pass
                user.setPassword(passwordEncoder.encode(novaPassword));

                // limpar token
                user.setResetToken(null);
                user.setResetTokenExpiry(null);

                repository.save(user);
                return true;
            }
        }
        return false;
    }

    public void deactivarUser(String email) {
        // procurar o utilizador na base de dados
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        // mudar para falso pois ja nao esta ativo
        user.setActive(false);

        // para que o username possa ser reutilizado
        String timestamp = String.valueOf(System.currentTimeMillis());
        // user.setEmail("deact_" + timestamp + "_" + user.getEmail());
        user.setUsername("deact_" + timestamp + "_" + user.getUsername());

        // guardar
        repository.save(user);
    }

    public Optional<User> obterPerfilComCompras(String email) {
        return repository.findByEmailWithOrders(email);
    }
}