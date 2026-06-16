package com.example.AuthSystem.auth.dto.authrequest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(
  @Email
  @NotBlank
  String email
){ }
