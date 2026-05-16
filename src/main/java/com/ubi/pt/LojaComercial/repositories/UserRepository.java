//o repositório é onde o JAP vai lidar com as operações da base de dados

package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.ubi.pt.LojaComercial.entities.User;

public interface UserRepository extends JpaRepository<User, Long>{
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByResetToken(String resetToken);
}