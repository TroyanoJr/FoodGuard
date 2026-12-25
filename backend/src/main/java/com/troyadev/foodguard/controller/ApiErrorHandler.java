package com.troyadev.foodguard.controller;
import java.util.Map;
import java.util.LinkedHashMap;
import com.troyadev.foodguard.service.ApiException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiErrorHandler {
    public record ErrorBody(String code,String message,Map<String,String> fields) {}
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> api(ApiException e){return response(e.status(),e.code(),e.getMessage(),Map.of());}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException e){
        Map<String,String> fields=new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f->fields.putIfAbsent(f.getField(),"INVALID_VALUE"));
        return response(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR","Invalid input",fields);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorBody> malformed(Exception e){return response(HttpStatus.BAD_REQUEST,"INVALID_REQUEST","Invalid request format",Map.of());}
    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErrorBody> concurrent(Exception e){return response(HttpStatus.CONFLICT,"CONCURRENT_MODIFICATION","Reload the batch",Map.of());}
    private ResponseEntity<ErrorBody> response(HttpStatus status,String code,String message,Map<String,String> fields){
        return ResponseEntity.status(status).body(new ErrorBody(code,message,fields));
    }
}
