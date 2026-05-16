package com.ubi.pt.LojaComercial.config;

import com.ubi.pt.LojaComercial.entities.Product;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository; 
import com.ubi.pt.LojaComercial.repositories.ProductRepository; 
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, ProductRepository productRepository, PasswordEncoder passwordEncoder) {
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


            if (productRepository.count() == 0) {
                
                // Carro 1: VW Scirocco
                Product scirocco = new Product();
                scirocco.setName("VW Scirocco 2.0 TDI");
                scirocco.setBrand("VW");
                scirocco.setModel("Scirocco 2.0 TDI");
                scirocco.setYear(2012);
                scirocco.setPrice(12000.0);
                scirocco.setQuantity(3); // Stock inicial de teste
                
                productRepository.save(scirocco);

                // Carro 2: VW Golf 7 R
                Product golf = new Product();
                golf.setName("VW Golf 7 R");
                golf.setBrand("VW");
                golf.setModel("Golf 7 R");
                golf.setYear(2014);
                golf.setPrice(23900.0);
                golf.setQuantity(2); // Stock inicial de teste
                
                productRepository.save(golf);

                System.out.println("Produtos de teste da Car Shop inicializados com sucesso!");
            }

        };
    }
}