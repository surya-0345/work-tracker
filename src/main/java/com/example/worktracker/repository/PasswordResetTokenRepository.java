package com.example.worktracker.repository;

import com.example.worktracker.entity.PasswordResetToken;
import com.example.worktracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    PasswordResetToken findByToken(String token);

    PasswordResetToken findByUser(User user);

    void deleteByUser(User user);
}
