package com.jwtapp.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
		Map<String, String> error = new HashMap<>();
		error.put("status", "401");
		error.put("error", "Unauthorized");
		error.put("message", ex.getMessage());

		return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}
	
	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<Map<String, String>> handleUserAlreadyExists(UserAlreadyExistsException ex) {
	    Map<String, String> error = new HashMap<>();
	    error.put("status", "409");
	    error.put("error", "Conflict");
	    error.put("message", ex.getMessage());
	    
	    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	}
}