package com.autopagador.service;

import com.autopagador.dto.AuthResponse;
import com.autopagador.dto.UserResponse;
import com.autopagador.entity.RefreshToken;
import com.autopagador.entity.Role;
import com.autopagador.entity.User;
import com.autopagador.exception.ApiException;
import com.autopagador.security.JwtService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserService userService;
  private final JwtService jwtService;
  private final TokenService tokenService;
  private final AuthenticationManager authenticationManager;

  public AuthService(UserService userService,
                     JwtService jwtService,
                     TokenService tokenService,
                     AuthenticationManager authenticationManager) {
    this.userService = userService;
    this.jwtService = jwtService;
    this.tokenService = tokenService;
    this.authenticationManager = authenticationManager;
  }

  public AuthResponse register(String name, String email, String password) {
    Role role = userService.isFirstUser() ? Role.ADMIN : Role.USER;
    User user = userService.createUser(name, email, password, role);
    return buildAuthResponse(user);
  }

  public AuthResponse login(String email, String password) {
    try {
      authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    } catch (AuthenticationException ex) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
    }
    User user = userService.getByEmail(email);
    return buildAuthResponse(user);
  }

  public AuthResponse refresh(String refreshToken) {
    RefreshToken token = tokenService.validateRefreshToken(refreshToken);
    tokenService.revokeToken(token);
    return buildAuthResponse(token.getUser());
  }

  private AuthResponse buildAuthResponse(User user) {
    String accessToken = jwtService.generateAccessToken(user.getEmail(), Map.of(
      "role", user.getRole().name(),
      "userId", user.getId()
    ));
    RefreshToken refreshToken = tokenService.createRefreshToken(user);
    UserResponse userResponse = new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    return new AuthResponse(accessToken, refreshToken.getToken(), userResponse);
  }
}
