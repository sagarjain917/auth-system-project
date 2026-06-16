package com.example.AuthSystem.auth.dto.authrequest;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthRegisterRequest{
  @NotBlank
  private String firstName;

  @NotBlank
  private String lastName;

  @NotNull
  @Size(min=8, max=20)
  private String otp;

  @Email
  @NotBlank
  private String email;
  
  @NotBlank
  private String password;
  
  @NotBlank
  private String confirmPassword;
  
  private LocalDate dateOfBirth;
}
