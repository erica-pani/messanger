package com.web.messanger.controller;

import com.web.messanger.service.CustomUserDetailsService;
import com.web.messanger.service.JWTService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class AuthController {

  public record LoginRequest(String username, String password) {}

  public record LoginResponse(String token) {}

  private final AuthenticationManager authenticationManager;
  private final CustomUserDetailsService userDetailsService;
  private final JWTService jwtService;

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));

    UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.username());

    return ResponseEntity.ok(
        new LoginResponse(jwtService.generateToken(userDetails.getUsername())));
  }
}
