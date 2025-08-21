package com.sparta.internship.user.dto.response;

import com.sparta.internship.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AdminGrantResponse {
    private String username;
    private String nickname;
    private List<RoleItem> roles;
    @Getter
    @AllArgsConstructor
    public static class RoleItem {
        private String role;
    }
    public static AdminGrantResponse from(User user) {
        return new AdminGrantResponse(user.getUsername(), user.getNickname(),
                List.of(new RoleItem("Admin")));
    }
}
