package com.autopagador.service;

import com.autopagador.entity.RefreshToken;
import com.autopagador.entity.User;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.RefreshTokenRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
  private final RefreshTokenRepository refreshTokenRepository;
  private final long refreshExpirationDays;

  public TokenService(RefreshTokenRepository refreshTokenRepository,
                      @Value("${app.jwt.refresh-expiration-days}") long refreshExpirationDays) {
    this.refreshTokenRepository = refreshTokenRepository;
    this.refreshExpirationDays = refreshExpirationDays;
  }

  public RefreshToken createRefreshToken(User user) {
    RefreshToken token = new RefreshToken();
    token.setUser(user);
    token.setToken(UUID.randomUUID().toString());
    token.setExpiresAt(Instant.now().plus(refreshExpirationDays, ChronoUnit.DAYS));
    return refreshTokenRepository.save(token);
  }

  public RefreshToken validateRefreshToken(String token) {
    RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
      .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token inválido"));
    if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token expirado");
    }
    return refreshToken;
  }

  public void revokeToken(RefreshToken token) {
    token.setRevoked(true);
    refreshTokenRepository.save(token);
  }
}
