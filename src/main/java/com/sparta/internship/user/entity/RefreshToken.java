package com.sparta.internship.user.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class RefreshToken {
    private Long id;
    private String username;
    private String token;
    private LocalDateTime expiryDate;
    private boolean revoked;

    /** 토큰 회전(재발급) */
    public void rotate(String newToken, LocalDateTime newExpiryDate) {
        this.token = newToken;
        this.expiryDate = newExpiryDate;
        this.revoked = false;
    }

    /** 만료/무효 여부 */
    public boolean isInvalidAt(LocalDateTime now) {
        return revoked || expiryDate.isBefore(now);
    }

    /** 명시적 무효화(로그아웃 등) */
    public void revoke() {
        this.revoked = true;
    }
}
