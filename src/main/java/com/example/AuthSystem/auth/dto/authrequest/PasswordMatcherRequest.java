package com.example.AuthSystem.auth.dto.authrequest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordMatcherRequest (
  
  @Email
  @NotBlank
  String email,

  @NotBlank
  String password,

  @NotBlank
  String confirmPassword
){ }
