package com.sparta.internship.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ErrorResponse {
    private Error error;

    @Getter
    @AllArgsConstructor
    public static class Error {
        private String code;
        private String message;
    }
    public static ErrorResponse userAlreadyExists() {
        return new ErrorResponse(new Error("USER_ALREADY_EXISTS", "이미 가입된 사용자입니다."));
    }
    public static ErrorResponse invalidCredentials() {
        return new ErrorResponse(new Error("INVALID_CREDENTIALS", "아이디 또는 비밀번호가 올바르지 않습니다."));
    }
    public static ErrorResponse invalidToken() {
        return new ErrorResponse(new Error("INVALID_TOKEN", "유효하지 않은 인증 토큰입니다."));
    }
    public static ErrorResponse accessDenied() {
        return new ErrorResponse(new Error("ACCESS_DENIED", "관리자 권한이 필요한 요청입니다. 접근 권한이 없습니다."));
    }
    public static ErrorResponse unauthorized() {
        return new ErrorResponse(new Error("UNAUTHORIZED", "인증이 필요합니다."));
    }
    public static ErrorResponse validation(String msg) {
        return new ErrorResponse(new Error("VALIDATION_ERROR", msg));
    }
    public static ErrorResponse notFound(String msg) {
        return new ErrorResponse(new Error("NOT_FOUND", msg));
    }
    public static ErrorResponse error(String msg) {
        return new ErrorResponse(new Error("ERROR", msg));
    }
}
