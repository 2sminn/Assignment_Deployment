package com.sparta.internship.security.jwt;

import com.sparta.internship.security.userdetails.UserDetailsServiceImpl;
import com.sparta.internship.user.repository.port.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j(topic = "JWT 검증 및 인가")
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;
    private final RefreshTokenRepository refreshTokenRepository;

    public JwtAuthorizationFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService,
                                  RefreshTokenRepository refreshTokenRepository) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String uri = req.getRequestURI();
        if (uri.startsWith("/v3/api-docs") || uri.startsWith("/swagger-ui")
                || uri.equals("/doc") || uri.startsWith("/doc/")
                || uri.equals("/docs") || uri.startsWith("/docs/")
                || "OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String accessToken = jwtUtil.getJwtFromHeader(req);
        String refreshToken = jwtUtil.getRefreshTokenFromHeader(req);

        if (StringUtils.hasText(accessToken)) {
            if (jwtUtil.validateToken(accessToken)) {
                Claims info = jwtUtil.getUserInfoFromToken(accessToken);
                setAuthentication(info.getSubject());
            } else if (StringUtils.hasText(refreshToken)) {
                var stored = refreshTokenRepository.findByToken(refreshToken);
                if (stored.isPresent() && !stored.get().isInvalidAt(LocalDateTime.now())
                        && jwtUtil.validateToken(refreshToken)) {
                    // 재발급
                    String newAccess = jwtUtil.refreshAccessToken(refreshToken); // Bearer 포함
                    res.addHeader(JwtUtil.AUTHORIZATION_HEADER, newAccess);
                    setAuthentication(stored.get().getUsername());
                } else {
                    log.debug("Refresh Token 검증 실패 또는 만료/무효화됨");
                }
            } else {
                res.setStatus(401);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"error\":{\"code\":\"INVALID_TOKEN\",\"message\":\"유효하지 않은 인증 토큰입니다.\"}}");
                return;
            }
        }
        chain.doFilter(req, res);
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/v3/api-docs")     // 문서 JSON
                || uri.startsWith("/swagger-ui")      // 정적 리소스
                || uri.equals("/doc") || uri.startsWith("/doc/")   // 커스텀 UI 경로(사용시)
                || uri.equals("/docs") || uri.startsWith("/docs/") // 커스텀 UI 경로(현재 yml)
                || "OPTIONS".equalsIgnoreCase(request.getMethod()); // Preflight
    }

    private void setAuthentication(String username) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication authentication = createAuthentication(username);
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private Authentication createAuthentication(String username) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }
}
