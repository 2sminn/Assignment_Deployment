package com.sparta.internship.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class TestAuthClient {

    private final MockMvc mvc;
    private final ObjectMapper om;

    public TestAuthClient(MockMvc mvc, ObjectMapper om) {
        this.mvc = mvc;
        this.om = om;
    }

    public static record Tokens(String accessBearer, String bareAccess, String refreshTokenHeader) {}

    public Tokens signupAndLogin(String username, String password, String nickname) throws Exception {
        // signup
        mvc.perform(post("/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {"username":"%s","password":"%s","nickname":"%s"}
                         """.formatted(username, password, nickname)))
                .andReturn();

        // login (controller path)
        MvcResult res = mvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {"username":"%s","password":"%s"}
                         """.formatted(username, password)))
                .andReturn();

        String bearer = res.getResponse().getHeader("Authorization");
        String rt = res.getResponse().getHeader("Refresh-Token");
        String body = res.getResponse().getContentAsString();

        JsonNode node = om.readTree(body);
        String bare = node.get("token").asText();

        assertThat(bearer).isNotBlank();
        assertThat(rt).isNotBlank();
        assertThat(bare).isNotBlank();

        return new Tokens(bearer, bare, rt);
    }
}
