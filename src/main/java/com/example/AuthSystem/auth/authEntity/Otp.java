package com.example.AuthSystem.auth.authEntity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

  @Builder
@Entity
@Table(name="otps")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Otp {
  
  @Id
  @GeneratedValue(strategy=GenerationType.IDENTITY)
  private long id;

  private String email;

  private String otp;

  private LocalDateTime createdAt;

  private LocalDateTime expiredAt;

  private int attempt;

  private boolean used;

  @PrePersist
  public void prePersist() {
    this.createdAt = LocalDateTime.now();
  }
}


