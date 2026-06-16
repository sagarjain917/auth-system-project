package com.example.AuthSystem.auth.authRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AuthSystem.auth.authEntity.Role;
import com.example.AuthSystem.auth.authEntity.RoleType;

public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByRole(RoleType role);
}