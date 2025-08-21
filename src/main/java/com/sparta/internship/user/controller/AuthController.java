package com.sparta.internship.user.controller;

import com.sparta.internship.security.jwt.JwtUtil;
import com.sparta.internship.user.dto.request.LoginRequestDto;
import com.sparta.internship.user.dto.request.SignupRequestDto;
import com.sparta.internship.user.dto.response.LoginResponseDto;
import com.sparta.internship.user.dto.response.SignupResponseDto;
import com.sparta.internship.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "사용자 API", description = "사용자 관련 API")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "회원가입", description = "회원가입 합니다.")
    @ApiResponse(responseCode = "200", description = "회원가입 성공")
    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDto> signup(@Valid @RequestBody SignupRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @Operation(summary = "로그인", description = "로그인 합니다.")
    @ApiResponse(responseCode = "200", description = "로그인 성공")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request,
                                                  HttpServletResponse response) {
        var tokens = authService.login(request);
        response.addHeader(JwtUtil.AUTHORIZATION_HEADER, tokens.accessBearer());
        response.addHeader(JwtUtil.REFRESH_TOKEN_HEADER, tokens.refresh());
        return ResponseEntity.ok(new LoginResponseDto(tokens.bareAccess()));
    }

    @Operation(summary = "Access토큰 재발급", description = "토큰이 만료되어 새로운 토큰 발급")
    @ApiResponse(responseCode = "200", description = "토큰 재발급 성공")
    @PostMapping("/token/refresh")
    public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request, HttpServletResponse response) {
        String rt = jwtUtil.getRefreshTokenFromHeader(request);
        if (!StringUtils.hasText(rt)) {
            return ResponseEntity.badRequest().body(new LoginResponseDto(null));
        }
        String newAccess = authService.refreshAccessToken(rt);
        response.addHeader(JwtUtil.AUTHORIZATION_HEADER, newAccess);
        String bare = newAccess.startsWith(JwtUtil.BEARER_PREFIX)
                ? newAccess.substring(JwtUtil.BEARER_PREFIX.length())
                : newAccess;
        return ResponseEntity.ok(new LoginResponseDto(bare));
    }
}
