package com.example.AuthSystem.auth.exception;

public class OtpIsNotMatchedException extends RuntimeException {
  public OtpIsNotMatchedException(String message){
    super(message);
  }
}
