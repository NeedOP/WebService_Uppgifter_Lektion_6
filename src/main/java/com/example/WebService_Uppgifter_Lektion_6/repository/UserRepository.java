package com.example.WebService_Uppgifter_Lektion_6.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.example.WebService_Uppgifter_Lektion_6.model.UserEntity;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
}