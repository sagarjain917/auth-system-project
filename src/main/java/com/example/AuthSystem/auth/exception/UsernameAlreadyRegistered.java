package com.example.AuthSystem.auth.exception;

public class UsernameAlreadyRegistered extends RuntimeException {
  public UsernameAlreadyRegistered(String message){
    super(message);
  }
}
