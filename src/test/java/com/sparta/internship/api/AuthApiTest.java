package com.sparta.internship.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 컨트롤러 /signup, /login 경로 기준(전역 예외 핸들러 작동)
 */
@SpringBootTest(properties = {
        // 테스트용 고정 시크릿(임의 Base64 32바이트)
        "jwt.secret.key=Y2hhbmdlbWUtbWUtdGVzdC1zZWNyZXQta2V5LTI1Ni1iaXQ=",
        "app.bootstrap.admin.enabled=false"
})
@AutoConfigureMockMvc
class AuthApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    private static String uname() { return "user" + UUID.randomUUID().toString().replace("-", "").substring(0,5); }

    @Test
    @DisplayName("회원가입 성공 → 201, USER 역할 포함")
    void signup_success() throws Exception {
        String username = uname();
        mvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"username":"%s","password":"Aa123456!","nickname":"성민"}
                        """.formatted(username)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.nickname").value("성민"))
                .andExpect(jsonPath("$.roles[0].role", anyOf(equalTo("USER"), equalTo("User")))); // 구현체에 따라 대소문자 차이 허용
    }

    @Test
    @DisplayName("회원가입 실패(중복 아이디) → 400, USER_ALREADY_EXISTS")
    void signup_duplicate() throws Exception {
        String username = uname();
        // 사전 가입
        userRepository.save(User.create(null, username, passwordEncoder.encode("Aa123456!"), "힝구"));

        mvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"username":"%s","password":"Aa123456!","nickname":"힝구"}
                        """.formatted(username)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("USER_ALREADY_EXISTS"));
    }

    @Test
    @DisplayName("로그인 성공 → 200, 바디 token + 헤더 Authorization/Refresh-Token")
    void login_success() throws Exception {
        String username = uname();
        String pwd = "Aa123456!";
        userRepository.save(User.create(null, username, passwordEncoder.encode(pwd), "성민"));

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {"username":"%s","password":"%s"}
                         """.formatted(username, pwd)))
                .andExpect(status().isOk())
                .andExpect(header().string("Authorization", startsWith("Bearer ")))
                .andExpect(header().string("Refresh-Token", notNullValue()))
                .andExpect(jsonPath("$.token", not(isEmptyOrNullString())));
    }

    @Test
    @DisplayName("로그인 실패(비밀번호 불일치) → 401, INVALID_CREDENTIALS")
    void login_fail_badPassword() throws Exception {
        String username = uname();
        userRepository.save(User.create(null, username, passwordEncoder.encode("Aa123456!"), "성민"));

        mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {"username":"%s","password":"Wrong999!"}
                         """.formatted(username)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));
    }
}
