package com.example.AuthSystem.auth.authcontroller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AuthSystem.auth.AuthInterface;
import com.example.AuthSystem.auth.authservices.AuthService;
import com.example.AuthSystem.auth.authservices.factory.AuthLoginFactory;
import com.example.AuthSystem.auth.dto.authrequest.AuthLoginRequest;
import com.example.AuthSystem.auth.dto.authrequest.AuthRegisterRequest;
import com.example.AuthSystem.auth.dto.authrequest.EmailRequest;
import com.example.AuthSystem.auth.dto.authrequest.OtpAndEmailRequest;
import com.example.AuthSystem.auth.dto.authrequest.PasswordMatcherRequest;
import com.example.AuthSystem.auth.dto.authrequest.RefreshTokenRequest;
import com.example.AuthSystem.auth.dto.authresponse.AuthResponse;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {
  
  private final AuthService authService;
  private final AuthLoginFactory authLoginFactory;

  private static final Logger log =
    LoggerFactory.getLogger(AuthController.class);

  @GetMapping("/check")
  public String chech(){
    return "System is running";
  }

  @PostMapping("/login")
  public ResponseEntity<?> userLogin(@Valid @RequestBody AuthLoginRequest request){
    
    log.info("Login API called for email={}", request.email());

    AuthInterface auth = authLoginFactory.getAuth(request);

    AuthResponse token = auth.authLogin(request);

    log.info("Login seccessfullu for email={}", request.email());

    return ResponseEntity
              .ok()
              .header("Authorization","Bearer " + token.accessToken())
              .body(token);
  }

  
  @PostMapping("/register")
  public ResponseEntity<?> userRegister(@Valid @RequestBody AuthRegisterRequest request){
    
    log.info("Register API called for={}");

    authService.register(request);

    return ResponseEntity.status(201).body("user is register");
  }
  
  @PostMapping("/logout")
  public ResponseEntity<?> userLogout(@Valid @RequestBody RefreshTokenRequest request){
    
    authService.logout(request.refreshToken());
    return ResponseEntity.status(200).body("user successfully logout");
  }

  @PostMapping("/refresh-token")
  public ResponseEntity<?> userRefreshToken(
   @Valid @RequestBody RefreshTokenRequest request){

    return ResponseEntity.ok(
      authService.refreshToken(request.refreshToken())
    );
  }

  @PostMapping("/forgot-password/send-otp")
  public ResponseEntity<?> emailVerifyForPasswordChange(@Valid @RequestBody EmailRequest request){
    authService.sendingForgotPasswordOtp(request);
    
    return ResponseEntity.status(200).body("OTP has been sent");
  }

  @PostMapping("/register/send-otp")
  public ResponseEntity<?> generateRegistraionOtp(@Valid @RequestBody EmailRequest request){
    authService.sendingRegistrationOtp(request);
    
    return ResponseEntity.status(200).body("OTP has been sent");
  }

  @PostMapping("/forgot-password/reset")
  public ResponseEntity<?> resetPasswordApi(@Valid @RequestBody PasswordMatcherRequest request){
  
    authService.resetPassword(request);

    return ResponseEntity.status(200).body("password has been reset Successfully");
  }

  @PostMapping("/otp-verification")
  public ResponseEntity<?> otpVerification(@Valid @RequestBody OtpAndEmailRequest request){
    authService.OtpMatcher(request);
    
    return ResponseEntity.status(200).body("otp successfully verified");
  }
}