package com.mediqueue.mediqueue_backend.repository;

import com.mediqueue.mediqueue_backend.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {

    boolean existsByToken(String token);
    void deleteByExpiresAtBefore(LocalDateTime now);
}
