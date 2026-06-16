package com.example.AuthSystem.auth.dto.authrequest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthLoginRequest(
  

  String loginType,
  
  @Email
  @NotBlank
  String email,
  
  @NotBlank
  @Size(min=8, max=20)
  String password
) {}
