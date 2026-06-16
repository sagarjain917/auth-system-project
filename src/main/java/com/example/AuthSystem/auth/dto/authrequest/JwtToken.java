package com.example.AuthSystem.auth.dto.authrequest;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
@NoArgsConstructor
public class JwtToken {
  private String accessToken;
  private String refreshToken;
  private String tokenType;
}