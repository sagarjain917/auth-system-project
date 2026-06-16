package com.example.AuthSystem.userdetails;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.AuthSystem.user.entity.User;
import com.example.AuthSystem.user.repository.UserRepository;

@Service
public class CustomUserDetailsServices implements UserDetailsService{

  private final UserRepository userRepository;

  public CustomUserDetailsServices(UserRepository userRepository){
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    
    User user = userRepository.findByEmail(username)
                  .orElseThrow(() -> new UsernameNotFoundException("user not found"));
    return user;
  }
}
