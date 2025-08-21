package com.sparta.internship.user.repository.port;

import com.sparta.internship.user.entity.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {
    Optional<RefreshToken> findByUsername(String username);
    Optional<RefreshToken> findByToken(String token);
    RefreshToken save(RefreshToken rt);
}
