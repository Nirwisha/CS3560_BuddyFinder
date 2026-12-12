package com.buddyfinder.classmate.web;

import com.buddyfinder.classmate.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InvalidMatchTypeException.class) ResponseEntity<?> invalidMatch(InvalidMatchTypeException e) { return error(HttpStatus.BAD_REQUEST, "INVALID_MATCH_TYPE", e); }
    @ExceptionHandler(ResourceNotFoundException.class) ResponseEntity<?> resourceNotFound(ResourceNotFoundException e) { return error(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", e); }
    @ExceptionHandler(SubjectNotFoundException.class) ResponseEntity<?> subjectNotFound(SubjectNotFoundException e) { return error(HttpStatus.NOT_FOUND, "SUBJECT_NOT_FOUND", e); }
    @ExceptionHandler(UpstreamUnavailableException.class) ResponseEntity<?> upstream(UpstreamUnavailableException e) { return error(HttpStatus.BAD_GATEWAY, "UPSTREAM_UNAVAILABLE", e); }
    @ExceptionHandler(StudentNotFoundException.class) ResponseEntity<?> student(StudentNotFoundException e) { return error(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", e); }
    @ExceptionHandler(BrokerUnavailableException.class) ResponseEntity<?> broker(BrokerUnavailableException e) { return error(HttpStatus.SERVICE_UNAVAILABLE, "BROKER_UNAVAILABLE", e); }
    private ResponseEntity<?> error(HttpStatus status, String code, Exception exception) { return ResponseEntity.status(status).body(Map.of("error", code, "message", exception.getMessage())); }
}
