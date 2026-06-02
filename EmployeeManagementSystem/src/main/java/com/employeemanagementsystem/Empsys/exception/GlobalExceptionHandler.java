package com.employeemanagementsystem.Empsys.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	//Resoruce not found exception handler
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(ResourceNotFoundException ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.NOT_FOUND.value());
		error.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}
	
	//Bad request exception handler
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Map<String, Object>> handleBadRequestException(BadRequestException ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.BAD_REQUEST.value());
		error.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	//duplicate resource exception
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicateResourceException(DuplicateResourceException ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.CONFLICT.value());
		error.put("error", HttpStatus.CONFLICT.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	}
	
	//Leave Approval Exception Handler
	@ExceptionHandler(LeaveApprovalException.class)
	public ResponseEntity<Map<String, Object>> handleLeaveApprovalException(LeaveApprovalException ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.BAD_REQUEST.value());
		error.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	//illegal argument exception handler
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.BAD_REQUEST.value());
		error.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}
	
	//generic exception handler
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
		
		Map<String, Object> error = new HashMap<>();
		error.put("timestap", LocalDateTime.now());
		error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
		error.put("error", HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
		error.put("message", ex.getMessage());
		
		return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}

}
