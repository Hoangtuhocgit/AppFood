package com.ecommerce.afood.repository;

import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(UserRole role);
}
