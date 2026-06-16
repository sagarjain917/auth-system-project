package com.example.AuthSystem.auth.authservices.strategy;

import org.springframework.stereotype.Service;

import com.example.AuthSystem.auth.AuthInterface;
import com.example.AuthSystem.auth.authservices.AuthService;
import com.example.AuthSystem.auth.dto.authrequest.AuthLoginRequest;
import com.example.AuthSystem.auth.dto.authrequest.AuthRegisterRequest;
import com.example.AuthSystem.auth.dto.authresponse.AuthResponse;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ManualAuthStrategy implements AuthInterface{

  private final AuthService authService;

  @Override
  public AuthResponse authLogin(AuthLoginRequest request) {
    return authService.login(request);
  }

  @Override
  public void authRegister(AuthRegisterRequest request) {
    authService.register(request);
  }
}