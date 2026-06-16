package com.example.AuthSystem.common.globalexception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.AuthSystem.auth.dto.authresponse.ErrorResponse;
import com.example.AuthSystem.auth.exception.AccuntLockedException;
import com.example.AuthSystem.auth.exception.InvailidCredentialsException;

@RestControllerAdvice
public class GlobalExceptionHandle {

  @ExceptionHandler(InvailidCredentialsException.class)
  public ResponseEntity<ErrorResponse> handleInvalidCredentials(
    InvailidCredentialsException ex
  ){

    ErrorResponse error = new ErrorResponse(
      ex.getMessage(),
      HttpStatus.UNAUTHORIZED.value()
    );

    return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler(AccuntLockedException.class)
    public ResponseEntity<ErrorResponse> handleAccountLocked(
            AccuntLockedException ex
    ) {

        ErrorResponse error = new ErrorResponse(
                ex.getMessage(),
                HttpStatus.FORBIDDEN.value()
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }
}