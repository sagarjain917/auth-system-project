package com.example.AuthSystem.auth.authservices;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.AuthSystem.auth.authEntity.Otp;
import com.example.AuthSystem.auth.authEntity.Role;
import com.example.AuthSystem.auth.authEntity.RoleType;
import com.example.AuthSystem.auth.authEntity.Token;
import com.example.AuthSystem.auth.authRepository.OtpRepository;
import com.example.AuthSystem.auth.authRepository.RoleRepository;
import com.example.AuthSystem.auth.authRepository.TokenRepository;
import com.example.AuthSystem.auth.dto.authrequest.AuthLoginRequest;
import com.example.AuthSystem.auth.dto.authrequest.AuthRegisterRequest;
import com.example.AuthSystem.auth.dto.authrequest.EmailRequest;
import com.example.AuthSystem.auth.dto.authrequest.OtpAndEmailRequest;
import com.example.AuthSystem.auth.dto.authrequest.PasswordMatcherRequest;
import com.example.AuthSystem.auth.dto.authresponse.AuthResponse;
import com.example.AuthSystem.auth.exception.AccuntLockedException;
import com.example.AuthSystem.auth.exception.InvailidCredentialsException;
import com.example.AuthSystem.auth.exception.UsernameAlreadyRegistered;
import com.example.AuthSystem.auth.exception.UsernameNotFoundException;
import com.example.AuthSystem.jwt.JwtService;
import com.example.AuthSystem.notification.service.EmailServices;
import com.example.AuthSystem.user.entity.User;
import com.example.AuthSystem.user.repository.UserRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AuthService {

  private final UserRepository userRepository;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;
  private final OtpServices otpServices;
  private final OtpRepository otpRepository;
  private final EmailServices emailServices;
  private final TokenRepository tokenRepository;
  private final RoleRepository roleRepository;

  private static final Logger log =
    LoggerFactory.getLogger(AuthService.class);

  @Transactional
  public AuthResponse login(AuthLoginRequest request) {
    
    User userEntity = userRepository.findByEmail(request.email()).
               orElseThrow(() -> new UsernameNotFoundException("invalid Username"));

    if (!userEntity.isAccountNonLocked()){
      if (userEntity.getAccountLocked() != null &&
          userEntity.getAccountLocked().isAfter(LocalDateTime.now())) {
        throw new AccuntLockedException("your account is locked, try to login after sometime");
      }
      userEntity.setAccountLocked(null);
      userEntity.setFailedAttempt(0);
      userEntity.setAccountNonLocked(true);
    }

    if(!passwordEncoder.matches(request.password(), userEntity.getPassword())){
      userEntity.setFailedAttempt(userEntity.getFailedAttempt() + 1);
      
      if(userEntity.getFailedAttempt() >= 3) {
        userEntity.setAccountLocked(LocalDateTime.now().plusMinutes(15));
        userEntity.setAccountNonLocked(false);
      }
      
      userRepository.save(userEntity);

      throw new InvailidCredentialsException("Invalid password");
    }

    userEntity.setAccountLocked(null);
    userEntity.setFailedAttempt(0);
    userEntity.setAccountNonLocked(true);

    userRepository.save(userEntity);

    String accessToken =  jwtService.generateAccessToken(userEntity);
    String refreshToken = jwtService.generateRefreshToken(userEntity);
    String tokenType = "Bearer";
    
    Token token = Token.builder()
          .user(userEntity)
          .refreshToken(refreshToken)
          .build();

    tokenRepository.save(token);
    
    return new AuthResponse(
      request.email(),
      accessToken,
      refreshToken,
      tokenType
    );
  }
  
  @Transactional
  public void register(AuthRegisterRequest request) {

    String email = request.getEmail().toLowerCase().trim();

    log.info("Registration request received for email={}", email);

    if(userRepository.existsByEmail(email)){
      throw new UsernameAlreadyRegistered("email already registered");
    }

    passwordMatcher(request.getPassword(), request.getConfirmPassword(), email);
    
    Role role = roleRepository.findByRole(RoleType.USER_ROLE)
            .orElseThrow(() -> {
                log.error("Registration failed: USER_ROLE not found");
                return new RuntimeException("Role not found");
            });

    Set<Role> roles = new HashSet<>();
    roles.add(role);

    User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .dateOfBirth(request.getDateOfBirth())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .roles(roles)
                .build();
    
    userRepository.save(user);
  }

  @Transactional
  public void sendingRegistrationOtp(EmailRequest request){
     
    String email = request.email().toLowerCase().trim();

    log.info("email verifing request received for email={}", email);

    if(userRepository.existsByEmail(email)){
      log.warn("Registration failed: email already registered for email={}", email);
      throw new UsernameAlreadyRegistered("Username already registered");
    }
  
    String otp = otpServices.saveOtp(email);
    emailServices.sendOtpOnEmail(email, otp);
  }
  
  @Transactional
  public void resetPassword(PasswordMatcherRequest request){

    String email = request.email().toLowerCase().trim();

    log.info("Password reset request received for email={}", email);

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.warn("Password reset failed: email not found for email={}", email);
                return new RuntimeException("email not found");
            });
          
    if(!request.password().equals(request.confirmPassword())){
      log.warn("Password reset failed: password mismatch for email={}", email);
      throw new RuntimeException("password not matches");
    }

    user.setPassword(passwordEncoder.encode(request.password()));
    userRepository.save(user);
    log.info("Password updated successfully for email={}", email);
  }

  @Transactional
  public void sendingForgotPasswordOtp(EmailRequest request){
     
    String email = request.email().toLowerCase().trim();

    log.info("email verifing request received for email={}", email);

    User user = userRepository.findByEmail(email)
              .orElseThrow(() -> new RuntimeException("User not found"));
      
    String otp = otpServices.saveOtp(user.getEmail());
    emailServices.sendOtpOnEmail(email, otp);
  }

  public AuthResponse refreshToken(String refreshToken){
    
    log.info("Refresh token request received");

    Token token = tokenRepository.findByRefreshToken(refreshToken)
            .orElseThrow(() -> {
                log.warn("Invalid refresh token used");
                return new RuntimeException("token not found");
            });

    String email = jwtService.extractUsername(refreshToken);
    
    User user = userRepository.findByEmail(email)
                  .orElseThrow(() -> new UsernameNotFoundException("user not found"));
    
    if(!jwtService.isTokenValid(refreshToken, user)){
      throw new RuntimeException("invalid token");
    }

    String newAccessToken = jwtService.generateAccessToken(user);

    log.info("Generating new access token for user={}", email);

    return new AuthResponse(
        email,
        newAccessToken,
        refreshToken,
        "Bearer"
    );
  }

  public void logout(String refreshToken){

    Token token = tokenRepository.findByRefreshToken(refreshToken)
            .orElseThrow(() -> new RuntimeException("Token not found"));

    tokenRepository.delete(token);
  }
  
  private void passwordMatcher(String password, String confirmPassword, String email){
    if (password == null || confirmPassword == null || !password.equals(confirmPassword)){
      log.warn("password mismatch for email={}", email);
      throw new InvailidCredentialsException("password mismatch");
    }
  }

  public void OtpMatcher(OtpAndEmailRequest request){
    String email = request.email().toLowerCase().trim();  

    Otp otp = otpRepository.findTopByEmailOrderByCreatedAtDesc(email)
              .orElseThrow(() -> new RuntimeException("otp not valid"));
    
    if(otp.getExpiredAt().isBefore(LocalDateTime.now())){
      log.warn("Password reset failed: OTP expired for email={}", email);
      throw new RuntimeException("OTP expired");
    }
              
    if (!passwordEncoder.matches(request.otp(), otp.getOtp())) {
      log.warn("Password reset failed: invalid OTP for email={}", email);
      throw new RuntimeException("otp not matched");
    }
    
    otpRepository.delete(otp);
  }
}

