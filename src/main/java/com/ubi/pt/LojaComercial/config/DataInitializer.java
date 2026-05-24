package com.ubi.pt.LojaComercial.config;

import com.ubi.pt.LojaComercial.entities.Product;
import com.ubi.pt.LojaComercial.entities.User;
import com.ubi.pt.LojaComercial.repositories.UserRepository; 
import com.ubi.pt.LojaComercial.repositories.ProductRepository; 
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.ubi.pt.LojaComercial.entities.Product;
import com.ubi.pt.LojaComercial.repositories.ProductRepository;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin1").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin1");
                admin.setEmail("admin1@mail.com");
                // Aqui o Spring encripta a password automaticamente
                admin.setPassword(passwordEncoder.encode("admin123456")); 
                admin.setRole("ADMIN");
                
                userRepository.save(admin);
                System.out.println("Utilizador de teste criado: admin / admin123456");
            }
        };
    }

    @Bean
    CommandLineRunner createUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("user1").isEmpty()) {
                User user1 = new User();
                user1.setUsername("user1");
                user1.setEmail("user1@mail.com");
                user1.setPassword(passwordEncoder.encode("user123456"));
                user1.setRole("USER");

                userRepository.save(user1);
                System.out.println("Utilizador de teste criado: user1 / user123456");
            }
        };
    }

    @Bean
    CommandLineRunner createProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0){
                Product p1 = new Product();
                p1.setCategory("Cars");
                p1.setName("BMW M4");
                p1.setBrand("BMW");
                p1.setModel("M4");
                p1.setQuantity(4);
                p1.setYear(2016);
                p1.setOldPrice(BigDecimal.ZERO);
                p1.setPrice(BigDecimal.valueOf(59000));
                p1.setImageUrl("/images/BMW-M4.png");
                p1.setActive(true);

                Product p2 = new Product();
                p2.setCategory("Cars");
                p2.setName("VW Scirocco 2.0 TDI");
                p2.setBrand("VW");
                p2.setModel("Scirocco");
                p2.setQuantity(5);
                p2.setYear(2012);
                p2.setOldPrice(BigDecimal.ZERO);
                p2.setPrice(BigDecimal.valueOf(12000));
                p2.setImageUrl("/images/vw-scirocco.png");
                p2.setActive(true);

                Product p3 = new Product();
                p3.setCategory("Motorcycles");
                p3.setName("Ducati Panigale V4r");
                p3.setBrand("Ducati");
                p3.setModel("Panigale V4r");
                p3.setQuantity(2);
                p3.setYear(2020);
                p3.setOldPrice(BigDecimal.ZERO);
                p3.setPrice(BigDecimal.valueOf(30000));
                p3.setImageUrl("/images/ducati-v4r.png");
                p3.setActive(true);

                Product p4 = new Product();
                p4.setCategory("Cars");
                p4.setName("Audi A3 2.0 TDI");
                p4.setBrand("Audi");
                p4.setModel("A3");
                p4.setQuantity(3);
                p4.setYear(2016);
                p4.setOldPrice(BigDecimal.ZERO);
                p4.setPrice(BigDecimal.valueOf(18900));
                p4.setImageUrl("/images/audi-a3.png");
                p4.setActive(true);

                Product p5 = new Product();
                p5.setCategory("Cars");
                p5.setName("VW Golf 7R");
                p5.setBrand("VW");
                p5.setModel("Golf 7R");
                p5.setQuantity(4);
                p5.setYear(2014);
                p5.setOldPrice(BigDecimal.ZERO);
                p5.setPrice(BigDecimal.valueOf(23900));
                p5.setImageUrl("/images/golf-7R.png");
                p5.setActive(true);

                Product p6 = new Product();
                p6.setCategory("Cars");
                p6.setName("Mini Cooper 1.6 TDI");
                p6.setBrand("Mini");
                p6.setModel("Cooper");
                p6.setQuantity(2);
                p6.setYear(2014);
                p6.setOldPrice(BigDecimal.ZERO);
                p6.setPrice(BigDecimal.valueOf(8900));
                p6.setImageUrl("/images/mini-cooper-1.6.png");
                p6.setActive(true);

                Product p7 = new Product();
                p7.setCategory("Pieces");
                p7.setName("Disc Brembo");
                p7.setBrand("Brembo");
                p7.setModel("Prime");
                p7.setQuantity(10);
                p7.setYear(0);
                p7.setOldPrice(BigDecimal.ZERO);
                p7.setPrice(BigDecimal.valueOf(60));
                p7.setImageUrl("/images/disc.png");
                p7.setActive(true);

                Product p8 = new Product();
                p8.setCategory("Pieces");
                p8.setName("Brake Pads Brembo");
                p8.setBrand("Brembo");
                p8.setModel("Prime");
                p8.setQuantity(15);
                p8.setYear(0);
                p8.setOldPrice(BigDecimal.ZERO);
                p8.setPrice(BigDecimal.valueOf(40));
                p8.setImageUrl("/images/brake-pads.png");
                p8.setActive(true);
                
                Product p9 = new Product();
                p9.setCategory("Cars");
                p9.setName("VW Golf Variant 1.6 TDI");
                p9.setBrand("VW");
                p9.setModel("Golf Variant");
                p9.setQuantity(3);
                p9.setYear(2014);
                p9.setOldPrice(BigDecimal.valueOf(12900));
                p9.setPrice(BigDecimal.valueOf(10900));
                p9.setImageUrl("/images/golf-variant1.6tdi.png");
                p9.setActive(true);

                Product p10 = new Product();
                p10.setCategory("Cars");
                p10.setName("BMW 118D");
                p10.setBrand("BMW");
                p10.setModel("118D");
                p10.setQuantity(2);
                p10.setYear(2015);
                p10.setOldPrice(BigDecimal.valueOf(15900));
                p10.setPrice(BigDecimal.valueOf(14900));
                p10.setImageUrl("/images/bmw-118d.png");
                p10.setActive(true);
                
                Product p11 = new Product();
                p11.setCategory("Cars");
                p11.setName("Nissa Qashqai");
                p11.setBrand("Nissan");
                p11.setModel("Qashqai");
                p11.setQuantity(3);
                p11.setYear(2015);
                p11.setOldPrice(BigDecimal.valueOf(14900));
                p11.setPrice(BigDecimal.valueOf(12900));
                p11.setImageUrl("/images/nissan-qashqai.png");
                p11.setActive(true);
                
                Product p12 = new Product();
                p12.setCategory("Motorcycles");
                p12.setName("Suzuki GSX-R1000");
                p12.setBrand("Suzuki");
                p12.setModel("GSX-R1000");
                p12.setQuantity(2);
                p12.setYear(2018);
                p12.setOldPrice(BigDecimal.valueOf(17000));
                p12.setPrice(BigDecimal.valueOf(15900));
                p12.setImageUrl("/images/gsxr-1000.png");
                p12.setActive(true);

                Product p13 = new Product();
                p13.setCategory("Cars");
                p13.setName("VW Golf 7 GTI Clubsport");
                p13.setBrand("VW");
                p13.setModel("Golf 7 GTI Clubsport");
                p13.setQuantity(3);
                p13.setYear(2016);
                p13.setOldPrice(BigDecimal.valueOf(28900));
                p13.setPrice(BigDecimal.valueOf(27900));
                p13.setImageUrl("/images/golf7-GTI.png");
                p13.setActive(true);

                Product p14 = new Product();
                p14.setCategory("Cars");
                p14.setName("Ford Mustang Cabriolet");
                p14.setBrand("Ford");
                p14.setModel("Mustang Cabriolet");
                p14.setQuantity(2);
                p14.setYear(2016);
                p14.setOldPrice(BigDecimal.valueOf(38000));
                p14.setPrice(BigDecimal.valueOf(35900));
                p14.setImageUrl("/images/mustang-cabriolet.png");
                p14.setActive(true);

                productRepository.save(p1);
                productRepository.save(p2);
                productRepository.save(p3);
                productRepository.save(p4);
                productRepository.save(p5);
                productRepository.save(p6);
                productRepository.save(p7);
                productRepository.save(p8);
                productRepository.save(p9);
                productRepository.save(p10);
                productRepository.save(p11);
                productRepository.save(p12);
                productRepository.save(p13);
                productRepository.save(p14);
            }
        };
    }
}