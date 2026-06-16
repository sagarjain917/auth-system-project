package com.example.AuthSystem.auth.authRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AuthSystem.auth.authEntity.Token;
import com.example.AuthSystem.user.entity.User;

public interface TokenRepository extends JpaRepository<Token, Long> {
  
  Optional<Token> findByRefreshToken(String refreshToken);
  
  void deleteAllByUser(User user);

  Token save(Token token);
}
