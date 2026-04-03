package com.jwtapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jwtapp.component.JwtUtils;
import com.jwtapp.dto.LoginRequest;
import com.jwtapp.entity.User;
import com.jwtapp.exception.UserAlreadyExistsException;
import com.jwtapp.repository.UserRepository;

@RestController
public class AuthController {

	@Autowired private JwtUtils jwtUtils;
    @Autowired private AuthenticationManager authManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    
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
    public String login(@RequestBody LoginRequest loginRequest) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            return jwtUtils.generateToken(loginRequest.getUsername());
        } catch (Exception e) {
            return "Invalid Username or Password" + e.getMessage();
        }
    }
    
    @GetMapping("/profile")
    public String getUserProfile() {
        return "You are authorized user";
    }
}
