package com.example.AuthSystem.auth.exception;

public class UsernameNotFoundException extends RuntimeException{
  public UsernameNotFoundException(String message){
    super(message);
  } 
}