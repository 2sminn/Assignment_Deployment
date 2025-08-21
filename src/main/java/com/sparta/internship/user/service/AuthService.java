package com.sparta.internship.user.service;

import com.sparta.internship.common.exception.UserAlreadyExistsException;
import com.sparta.internship.security.jwt.JwtUtil;
import com.sparta.internship.user.dto.request.LoginRequestDto;
import com.sparta.internship.user.dto.request.SignupRequestDto;
import com.sparta.internship.user.dto.response.SignupResponseDto;
import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public SignupResponseDto signup(SignupRequestDto req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new UserAlreadyExistsException();
        }
        String encoded = passwordEncoder.encode(req.getPassword());
        User saved = userRepository.save(User.create(null, req.getUsername(), encoded, req.getNickname()));
        return SignupResponseDto.from(saved);
    }

    public IssuedTokens issueTokensFor(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        String accessBearer = jwtUtil.createAccessToken(user.getUsername(), user.getRole());
        var refresh = jwtUtil.createRefreshToken(user.getUsername(), user.getRole());
        return new IssuedTokens(accessBearer, refresh.getToken());
    }

    public IssuedTokens login(LoginRequestDto req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        return issueTokensFor(req.getUsername());
    }

    public String refreshAccessToken(String refreshToken) {
        return jwtUtil.refreshAccessToken(refreshToken);
    }

    public record IssuedTokens(String accessBearer, String refresh) {
        public String bareAccess() {
            return accessBearer.startsWith(JwtUtil.BEARER_PREFIX)
                    ? accessBearer.substring(JwtUtil.BEARER_PREFIX.length())
                    : accessBearer;
        }
    }
}
