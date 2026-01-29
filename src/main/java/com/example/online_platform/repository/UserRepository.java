package com.example.online_platform.repository;

import com.example.online_platform.entity.UserEntity;  // ✅ Correct entity
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {  // ✅ UserEntity here
    Optional<UserEntity> findByEmail(String email);  // ✅ UserEntity here
    boolean existsByEmail(String email);
}

