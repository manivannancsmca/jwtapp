package com.jwtapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jwtapp.component.JwtUtils;
import com.jwtapp.dto.JwtResponse;
import com.jwtapp.dto.LoginRequest;
import com.jwtapp.dto.RefreshTokenRequest;
import com.jwtapp.entity.RefreshToken;
import com.jwtapp.entity.User;
import com.jwtapp.exception.UserAlreadyExistsException;
import com.jwtapp.repository.RefreshTokenRepository;
import com.jwtapp.repository.UserRepository;
import com.jwtapp.service.RefreshTokenService;

@RestController
public class AuthController {

	@Autowired private JwtUtils jwtUtils;
    @Autowired private AuthenticationManager authManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    
    @PostMapping("/register")
    public String register(@RequestBody LoginRequest loginRequest) {   	
        
  
        if (userRepository.existsByUsername(loginRequest.getUsername())) {
            throw new UserAlreadyExistsException("இந்த பயனர் பெயர் ஏற்கனவே உள்ளது. தயவுசெய்து வேறு பெயரை முயற்சிக்கவும்.");
        }
        
        User user = User.builder()
                .username(loginRequest.getUsername())
                .password(passwordEncoder.encode(loginRequest.getPassword()))
                .build();
        
        userRepository.save(user);
        return "User registered successfully";
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {

            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );


            String accessToken = jwtUtils.generateToken(loginRequest.getUsername());

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(loginRequest.getUsername());

            return ResponseEntity.ok(new JwtResponse(accessToken, refreshToken.getToken()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body("Invalid Username or Password: " + e.getMessage());
        }
    }
    
    @GetMapping("/profile")
    public String getUserProfile() {
        return "You are authorized user";
    }
    
    @PostMapping("/refreshToken")
    public JwtResponse refreshToken(@RequestBody RefreshTokenRequest request) {
        return refreshTokenRepository.findByToken(request.getToken())
            .map(refreshTokenService::verifyExpiration)
            .map(RefreshToken::getUser)
            .map(user -> {
                String accessToken = jwtUtils.generateToken(user.getUsername());
                return new JwtResponse(accessToken, request.getToken());
            }).orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }
}
