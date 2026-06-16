package com.example.AuthSystem.auth.authservices;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.AuthSystem.auth.authEntity.Otp;
import com.example.AuthSystem.auth.authRepository.OtpRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OtpServices{

  private final OtpRepository otpRepository;
  private final PasswordEncoder passwordEncoder;

  private final SecureRandom SECURE_RANDOM = new SecureRandom();
  

  public String saveOtp(String email){
    otpRepository.deleteByUserEmail(email);
 
    int otpProcess = SECURE_RANDOM.nextInt(900000) + 100000;
    String otp = String.valueOf(otpProcess);

    Otp otpEntity = Otp.builder()
          .otp(passwordEncoder.encode(otp))
          .email(email)
          .expiredAt(LocalDateTime.now().plusMinutes(5))
          .build();

    otpRepository.save(otpEntity);
    return otp;
  }
}