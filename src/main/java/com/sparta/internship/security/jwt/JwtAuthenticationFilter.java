package com.sparta.internship.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sparta.internship.security.userdetails.UserDetailsImpl;
import com.sparta.internship.user.dto.request.LoginRequestDto;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
@Slf4j(topic = "로그인 및 JWT 생성")
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        try {
            var body = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (body.isBlank()) throw new RuntimeException("요청 본문이 비어 있습니다.");

            var req = new ObjectMapper().readValue(body, LoginRequestDto.class);
            var authToken = new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword());
            return authenticationManager.authenticate(authToken);

        } catch (IOException e) {
            throw new RuntimeException("요청 본문 파싱 오류", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain, Authentication authResult) {
        var principal = (UserDetailsImpl) authResult.getPrincipal();
        String username = principal.getUsername();
        var role = principal.getUser().getRole();

        String accessBearer = jwtUtil.createAccessToken(username, role);
        var refresh = jwtUtil.createRefreshToken(username, role);

        response.addHeader(JwtUtil.AUTHORIZATION_HEADER, accessBearer);
        response.addHeader(JwtUtil.REFRESH_TOKEN_HEADER, refresh.getToken());
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        try {
            String bare = accessBearer.substring(JwtUtil.BEARER_PREFIX.length());
            response.getWriter().write("{\"token\":\"" + bare + "\"}");
            response.getWriter().flush();
        } catch (IOException ignored) {}
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                              AuthenticationException failed) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        try {
            response.getWriter().write(
                    "{\"error\":{\"code\":\"INVALID_CREDENTIALS\",\"message\":\"아이디 또는 비밀번호가 올바르지 않습니다.\"}}"
            );
            response.getWriter().flush();
        } catch (IOException ignored) {}
    }
}
