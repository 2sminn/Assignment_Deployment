package com.sparta.internship.security.jwt;

import com.sparta.internship.user.entity.RefreshToken;
import com.sparta.internship.user.entity.UserRole;
import com.sparta.internship.user.repository.port.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;

@Slf4j(topic = "JwtUtil")
@Component
public class JwtUtil {

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String REFRESH_TOKEN_HEADER = "Refresh-Token";
    public static final String AUTHORIZATION_KEY = "role";
    public static final String BEARER_PREFIX = "Bearer ";

    private final long ACCESS_TOKEN_TIME = 15 * 60 * 1000L;
    private final long REFRESH_TOKEN_TIME = 7 * 24 * 60 * 60 * 1000L;

    @Value("${jwt.secret.key}")
    private String secretKey;
    private SecretKey key;
    private final RefreshTokenRepository refreshTokenRepository;

    public JwtUtil(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @PostConstruct
    public void init() {
        byte[] bytes = Base64.getDecoder().decode(secretKey);
        key = Keys.hmacShaKeyFor(bytes);
    }

    // AccessToken 생성 (헤더에 바로 넣을 수 있게 Bearer 포함)
    public String createAccessToken(String username, UserRole role) {
        String token = createToken(username, role, ACCESS_TOKEN_TIME);
        return BEARER_PREFIX + token;
    }

    // RefreshToken 생성/저장 (저장은 인메모리 Repo)
    public RefreshToken createRefreshToken(String username, UserRole role) {
        String token = createToken(username, role, REFRESH_TOKEN_TIME); // Bearer 미포함(순수 토큰 저장)
        LocalDateTime expiry = LocalDateTime.now().plusDays(7);

        var existing = refreshTokenRepository.findByUsername(username);
        if (existing.isPresent()) {
            var rt = existing.get();
            rt.rotate(token, expiry); // revoked=false로 회전
            return refreshTokenRepository.save(rt);
        } else {
            var rt = RefreshToken.builder()
                    .username(username)
                    .token(token)
                    .expiryDate(expiry)
                    .revoked(false)
                    .build();
            return refreshTokenRepository.save(rt);
        }
    }

    private String createToken(String username, UserRole role, long expirationMs) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .claim(AUTHORIZATION_KEY, role.getAuthority())
                .issuedAt(now)
                .expiration(validity)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getJwtFromHeader(HttpServletRequest request) {
        String bearer = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearer) && bearer.startsWith(BEARER_PREFIX)) {
            return bearer.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    public String getRefreshTokenFromHeader(HttpServletRequest request) {
        String raw = request.getHeader(REFRESH_TOKEN_HEADER);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        return raw.startsWith(BEARER_PREFIX) ? raw.substring(BEARER_PREFIX.length()) : raw;
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // RT 기반 AT 재발급
    public String refreshAccessToken(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            throw new IllegalArgumentException("유효한 Refresh Token이 필요합니다.");
        }

        var stored = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("저장된 Refresh Token이 없습니다."));

        if (stored.isInvalidAt(LocalDateTime.now())) {
            throw new IllegalArgumentException("만료되었거나 무효화된 Refresh Token입니다.");
        }
        if (!validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않은 Refresh Token입니다.");
        }

        Claims claims = getUserInfoFromToken(refreshToken);
        String username = claims.getSubject();
        String roleName = claims.get(AUTHORIZATION_KEY, String.class);
        UserRole role = "ROLE_ADMIN".equals(roleName) ? UserRole.ADMIN : UserRole.USER;

        return createAccessToken(username, role); // Bearer 포함
    }

    public Claims getUserInfoFromToken(String token) {
        return Jwts.parser().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }
}
