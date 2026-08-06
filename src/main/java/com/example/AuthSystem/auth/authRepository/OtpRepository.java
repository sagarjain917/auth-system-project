package com.example.AuthSystem.auth.authRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.AuthSystem.auth.authEntity.Otp;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long>{
  Optional<Otp> findTopByEmailOrderByCreatedAtDesc(String email);
  void deleteByEmail(String email);
}