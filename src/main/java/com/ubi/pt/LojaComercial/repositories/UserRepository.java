//o repositório é onde o JAP vai lidar com as operações da base de dados

package com.ubi.pt.LojaComercial.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ubi.pt.LojaComercial.entities.User;

public interface UserRepository extends JpaRepository<User, Integer>{
    public String findByEmail(String email);
}