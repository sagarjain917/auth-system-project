package com.example.AuthSystem.auth.authEntity;

import java.time.LocalDateTime;

import com.example.AuthSystem.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "tokens")
@Table
public class Token {
  
  @Id
  @GeneratedValue(strategy=GenerationType.IDENTITY)
  private long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Column(unique=true, nullable=false)
  private String refreshToken;

  private LocalDateTime createdAt;
  
  private LocalDateTime expiredAt;

  @PrePersist
  public void prePersist(){
    this.createdAt = LocalDateTime.now();
    this.expiredAt = LocalDateTime.now().plusDays(1);
  }
}