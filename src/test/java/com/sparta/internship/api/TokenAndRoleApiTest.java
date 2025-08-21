package com.sparta.internship.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.UserRepository;
import com.sparta.internship.util.TestAuthClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "jwt.secret.key=Y2hhbmdlbWUtbWUtdGVzdC1zZWNyZXQta2V5LTI1Ni1iaXQ=",
        "app.bootstrap.admin.enabled=false"
})
@AutoConfigureMockMvc
class TokenAndRoleApiTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    private static String uname() { return "user" + UUID.randomUUID().toString().replace("-", "").substring(0,6); }

    @Test
    @DisplayName("토큰 재발급 성공 → 200, 헤더 Authorization 갱신 + 바디 token")
    void refresh_success() throws Exception {
        var client = new TestAuthClient(mvc, om);
        String u = uname();
        var tokens = client.signupAndLogin(u, "Aa123456!", "성민");

        mvc.perform(post("/token/refresh")
                        .header("Refresh-Token", tokens.refreshTokenHeader()))
                .andExpect(status().isOk())
                .andExpect(header().string("Authorization", startsWith("Bearer ")))
                .andExpect(jsonPath("$.token", not(isEmptyOrNullString())));
    }

    @Test
    @DisplayName("관리자 롤 승격 성공 → 200, roles에 Admin 포함")
    void admin_grant_success() throws Exception {
        // 관리자 만들기
        String adminU = "admin" + UUID.randomUUID().toString().substring(0,4);
        var admin = User.create(null, adminU, passwordEncoder.encode("Aa123456!"), "관리자");
        admin.grantAdmin();
        admin = userRepository.save(admin);

        // 대상 USER
        String targetU = uname();
        var target = userRepository.save(User.create(null, targetU, passwordEncoder.encode("Aa123456!"), "성민"));

        // 로그인(컨트롤러 경로)
        var client = new TestAuthClient(mvc, om);
        var tokens = client.signupAndLogin(adminU, "Aa123456!", "관리자"); // 이미 존재해도 통과

        mvc.perform(patch("/admin/users/{id}/roles", target.getId())
                        .header("Authorization", tokens.accessBearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(targetU))
                .andExpect(jsonPath("$.roles[0].role", anyOf(equalTo("Admin"), equalTo("ADMIN"))));
    }

    @Test
    @DisplayName("USER 토큰으로 관리자 API 접근 → 403, ACCESS_DENIED")
    void admin_grant_accessDenied() throws Exception {
        // 일반 유저 생성/로그인
        var client = new TestAuthClient(mvc, om);
        String u = uname();
        var tokens = client.signupAndLogin(u, "Aa123456!", "성민");

        // 다른 유저를 대상
        var target = userRepository.save(User.create(null, uname(), passwordEncoder.encode("Aa123456!"), "민성"));

        mvc.perform(patch("/admin/users/{id}/roles", target.getId())
                        .header("Authorization", tokens.accessBearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
    }

    @Test
    @DisplayName("토큰 없이 관리자 API 접근 → 401, UNAUTHORIZED")
    void admin_grant_unauthorized() throws Exception {
        var target = userRepository.save(User.create(null, uname(), passwordEncoder.encode("Aa123456!"), "성민"));

        mvc.perform(patch("/admin/users/{id}/roles", target.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("토큰 재발급 - RefreshToken 헤더 누락 → 400")
    void refresh_missingHeader_badRequest() throws Exception {
        mvc.perform(post("/token/refresh"))
                .andExpect(status().isBadRequest());
    }
}
