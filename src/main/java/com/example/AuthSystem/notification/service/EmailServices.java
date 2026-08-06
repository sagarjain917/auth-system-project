package com.example.AuthSystem.notification.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class EmailServices {
  
  private final JavaMailSender javaMailSender;
  
  @Async
  public void sendOtpOnEmail(String email, String otp){
    SimpleMailMessage message = new SimpleMailMessage();

      message.setFrom("jain.sagar.tech@gmail.com");
      message.setTo(email);
      message.setSubject("otp verification");
      message.setText("your otp is " + otp);

			javaMailSender.send(message);
  } 
}