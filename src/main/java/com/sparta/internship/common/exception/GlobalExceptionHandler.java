package com.sparta.internship.common.exception;

import com.sparta.internship.common.dto.ErrorResponse;
import com.sparta.internship.user.controller.AdminController;
import com.sparta.internship.user.controller.AuthController;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(
        assignableTypes = {AuthController.class, AdminController.class})
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        var msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst().map(fe -> fe.getDefaultMessage()).orElse("잘못된 요청입니다.");
        return ResponseEntity.badRequest().body(ErrorResponse.validation(msg));
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUserExists(UserAlreadyExistsException e) {
        return ResponseEntity.badRequest().body(ErrorResponse.userAlreadyExists());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException e) {
        return ResponseEntity.status(401).body(ErrorResponse.invalidCredentials());
    }

    @ExceptionHandler({JwtException.class, ExpiredJwtException.class, IllegalStateException.class})
    public ResponseEntity<ErrorResponse> handleJwt(JwtException e) {
        return ResponseEntity.status(401).body(ErrorResponse.invalidToken());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleRse(ResponseStatusException e) {
        int s = e.getStatusCode().value();
        return switch (s) {
            case 401 -> ResponseEntity.status(401).body(ErrorResponse.unauthorized());
            case 403 -> ResponseEntity.status(403).body(ErrorResponse.accessDenied());
            case 404 -> ResponseEntity.status(404).body(ErrorResponse.notFound("리소스를 찾을 수 없습니다."));
            default -> ResponseEntity.status(s).body(ErrorResponse.error(e.getReason()));
        };
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArg(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(ErrorResponse.error(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception e) {
        return ResponseEntity.status(500).body(ErrorResponse.error("서버 내부 오류가 발생했습니다."));
    }
}
