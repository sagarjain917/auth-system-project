package com.example.AuthSystem.auth.dto.authresponse;

public record AuthResponse (
  String email,
  String accessToken,
  String refreshToken,
  String tokenType
){ }
