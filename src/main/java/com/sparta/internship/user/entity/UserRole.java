package com.sparta.internship.user.entity;

public enum UserRole {
    USER(Authority.USER),  // 일반 고객
    ADMIN(Authority.ADMIN);      // 최상위 관리자

    private final String authority;

    UserRole(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }

    public static class Authority {
        public static final String USER = "ROLE_USER";
        public static final String ADMIN = "ROLE_ADMIN";
    }
}

