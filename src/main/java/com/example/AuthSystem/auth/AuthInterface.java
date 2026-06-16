package com.example.AuthSystem.auth;

import com.example.AuthSystem.auth.dto.authrequest.AuthLoginRequest;
import com.example.AuthSystem.auth.dto.authrequest.AuthRegisterRequest;
import com.example.AuthSystem.auth.dto.authresponse.AuthResponse;

public interface  AuthInterface {
  AuthResponse authLogin(AuthLoginRequest request);
  void authRegister(AuthRegisterRequest request);
}