package com.autopagador.controller;

import com.autopagador.dto.AuthRequest;
import com.autopagador.dto.AuthResponse;
import com.autopagador.dto.RegisterRequest;
import com.autopagador.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request.getName(), request.getEmail(), request.getPassword());
  }

  @PostMapping("/login")
  public AuthResponse login(@Valid @RequestBody AuthRequest request) {
    return authService.login(request.getEmail(), request.getPassword());
  }

  @PostMapping("/refresh")
  public AuthResponse refresh(@RequestParam String refreshToken) {
    return authService.refresh(refreshToken);
  }
}
