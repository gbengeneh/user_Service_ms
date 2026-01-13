package com.semester3.user_service.service;

import com.semester3.user_service.entity.RefreshToken;
import com.semester3.user_service.entity.User;
import com.semester3.user_service.repository.RefreshTokenRepository;
import com.semester3.user_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${jwt.refreshExpirationMs:604800000}") // default: 7 days
    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    private String generateToken() {
        return UUID.randomUUID().toString();
    }

    private Instant tokenExpiryDate() {
        return Instant.now().plusMillis(refreshTokenDurationMs);
    }

    /**
     * Create or update a user's refresh token.
     */
    @Transactional
    public RefreshToken createRefreshToken(User user) {

        RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
                .orElseGet(() -> {
                    RefreshToken newToken = new RefreshToken();
                    newToken.setUser(user);
                    return newToken;
                });

        refreshToken.setToken(generateToken());
        refreshToken.setExpiryDate(tokenExpiryDate());

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Validate and rotate the refresh token.
     */
    @Transactional
    public RefreshToken verifyAndRotate(String oldToken) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(oldToken)
                .orElseThrow(() -> new IllegalStateException("Invalid refresh token"));

        if (storedToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(storedToken);
            throw new IllegalStateException("Refresh token expired");
        }

        // Delete old token and issue a new one
        refreshTokenRepository.delete(storedToken);
        return createRefreshToken(storedToken.getUser());
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Delete all refresh tokens for a given user.
     */
    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }
}
