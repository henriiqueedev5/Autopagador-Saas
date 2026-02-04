package com.autopagador.service;

import com.autopagador.dto.UserRequest;
import com.autopagador.entity.Role;
import com.autopagador.entity.User;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public User createUser(String name, String email, String password, Role role) {
    if (userRepository.existsByEmail(email)) {
      throw new ApiException(HttpStatus.CONFLICT, "Email já cadastrado");
    }
    User user = new User();
    user.setName(name);
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(password));
    user.setRole(role);
    return userRepository.save(user);
  }

  public boolean isFirstUser() {
    return userRepository.count() == 0;
  }

  public List<User> listUsers() {
    return userRepository.findAll();
  }

  public User updateUser(Long id, UserRequest request) {
    User user = getById(id);
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    if (request.getRole() != null) {
      user.setRole(request.getRole());
    }
    return userRepository.save(user);
  }

  public void deleteUser(Long id) {
    User user = getById(id);
    userRepository.delete(user);
  }

  public User getById(Long id) {
    return userRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
  }

  public User getByEmail(String email) {
    return userRepository.findByEmail(email)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
  }
}
