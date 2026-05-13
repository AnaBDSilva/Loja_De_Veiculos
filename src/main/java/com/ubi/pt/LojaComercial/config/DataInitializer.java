package com.ubi.pt.LojaComercial.config;

import com.ubi.pt.LojaComercial.entities.User; // Ajusta para o teu modelo
import com.ubi.pt.LojaComercial.repositories.UserRepository; // Ajusta para o teu repo
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin1").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin1");
                admin.setEmail("hello@mail.com");
                // Aqui o Spring encripta a password automaticamente
                admin.setPassword(passwordEncoder.encode("123456")); 
                admin.setRole("ADMIN");
                
                userRepository.save(admin);
                System.out.println("Utilizador de teste criado: admin / 123456");
            }
        };
    }
}