package com.buddyfinder.classmate.web;

import com.buddyfinder.classmate.domain.BrokerUnavailableException;
import com.buddyfinder.classmate.domain.InvalidMatchTypeException;
import com.buddyfinder.classmate.domain.ResourceNotFoundException;
import com.buddyfinder.classmate.domain.StudentNotFoundException;
import com.buddyfinder.classmate.domain.SubjectNotFoundException;
import com.buddyfinder.classmate.domain.UpstreamUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InvalidMatchTypeException.class)
    ResponseEntity<?> invalidMatch(InvalidMatchTypeException exception) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "INVALID_MATCH_TYPE", exception);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<?> resourceNotFound(ResourceNotFoundException exception) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", exception);
    }

    @ExceptionHandler(SubjectNotFoundException.class)
    ResponseEntity<?> subjectNotFound(SubjectNotFoundException exception) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "SUBJECT_NOT_FOUND", exception);
    }

    @ExceptionHandler(UpstreamUnavailableException.class)
    ResponseEntity<?> handleUpstreamUnavailable(UpstreamUnavailableException exception) {
        return buildErrorResponse(HttpStatus.BAD_GATEWAY, "UPSTREAM_UNAVAILABLE", exception);
    }

    @ExceptionHandler(StudentNotFoundException.class)
    ResponseEntity<?> handleStudentNotFound(StudentNotFoundException exception) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", exception);
    }

    @ExceptionHandler(BrokerUnavailableException.class)
    ResponseEntity<?> handleBrokerUnavailable(BrokerUnavailableException exception) {
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, "BROKER_UNAVAILABLE", exception);
    }

    private ResponseEntity<?> buildErrorResponse(HttpStatus status, String code, Exception exception) {
        return ResponseEntity.status(status)
                .body(Map.of("error", code, "message", exception.getMessage()));
    }
}
