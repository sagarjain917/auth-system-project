package com.example.AuthSystem.auth.authRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AuthSystem.auth.authEntity.Otp;

public interface OtpRepository extends JpaRepository<Otp, Long>{
  Optional<Otp> findTopByEmailOrderByCreatedAtDesc(String email);
  void deleteByUserEmail(String email);
}