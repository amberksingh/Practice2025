package com.example.Practice2025.advice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestControllerAdvice
public class ApplicationExceptionHandler {

//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    @ExceptionHandler
//    public Map<String, String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
//        System.out.println("Inside @RestControllerAdvice handleMethodArgumentNotValidException() method");
//        Map<String, String> map = new HashMap<>();
//        e.getBindingResult().getFieldErrors().forEach(fieldError -> {
//            map.put(fieldError.getField(), fieldError.getDefaultMessage());
//        });
//        return map;
//    }

    //@ResponseStatus(HttpStatus.BAD_REQUEST)
    //default HttpStatusCode, not mandatory as
    // return ResponseEntity.badRequest().body(map); can do same job
    //works for a single object with @RequestBody and @Valid on same object in method parameter
    // but not for public ResponseEntity<List<Question>> addMultipleQuestions(@RequestBody List<@Valid Question> questions),
    // we get jakarta.validation.ConstraintViolationException for list scenario
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        System.out.println("Inside @RestControllerAdvice handleMethodArgumentNotValidException() method");
        Map<String, String> errorMap = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fieldError -> {
            errorMap.put(fieldError.getField(), fieldError.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(errorMap);
    }


    //works for a list of objects with @RequestBody and @Valid on same object in method parameter
    // for e.g public ResponseEntity<List<Question>> addMultipleQuestions(@RequestBody List<@Valid Question> questions),
    // we get jakarta.validation.ConstraintViolationException for list scenario
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationException(ConstraintViolationException e) {
        System.out.println("Inside @RestControllerAdvice handleConstraintViolationException() method");
        Map<String, String> errorMap = new HashMap<>();
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            errorMap.put(String.valueOf(violation.getPropertyPath()), violation.getMessage());
        }

        return ResponseEntity.badRequest().body(errorMap);
    }
}
