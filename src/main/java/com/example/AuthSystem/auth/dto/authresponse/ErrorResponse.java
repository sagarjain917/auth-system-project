package com.example.AuthSystem.auth.dto.authresponse;

import java.time.LocalDateTime;

public class ErrorResponse {
  private String message;
  private int status;
  private LocalDateTime timeStamp;

  public ErrorResponse(String message, int status){
    this.message = message;
    this.status = status;
    this.timeStamp = LocalDateTime.now();
  }

  public String getMessage(){
    return message;
  }

  public int getStatus(){
    return status;
  }

  public LocalDateTime getTimeStamp(){
    return timeStamp;
  }
}
