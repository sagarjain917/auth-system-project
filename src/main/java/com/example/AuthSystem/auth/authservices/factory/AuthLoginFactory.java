package com.example.AuthSystem.auth.authservices.factory;

import org.springframework.stereotype.Service;

import com.example.AuthSystem.auth.AuthInterface;
import com.example.AuthSystem.auth.authservices.LoginType;
import com.example.AuthSystem.auth.authservices.strategy.ManualAuthStrategy;
import com.example.AuthSystem.auth.dto.authrequest.AuthLoginRequest;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthLoginFactory {
  
  private final ManualAuthStrategy manualAuthStrategy;

  public AuthInterface getAuth(AuthLoginRequest request){

    return switch (request.loginType()) {

      case LoginType.MANUAL -> manualAuthStrategy;
      default -> throw new IllegalArgumentException("invalid type");
         
    };
  }
}