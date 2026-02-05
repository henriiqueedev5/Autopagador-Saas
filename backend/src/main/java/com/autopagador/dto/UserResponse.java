package com.autopagador.dto;

import com.autopagador.entity.Role;
import java.time.Instant;

public class UserResponse {
  private Long id;
  private String name;
  private String email;
  private Role role;
  private Instant createdAt;

  public UserResponse(Long id, String name, String email, Role role, Instant createdAt) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.role = role;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public Role getRole() {
    return role;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
