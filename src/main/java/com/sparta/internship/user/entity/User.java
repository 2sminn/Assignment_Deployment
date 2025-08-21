package com.sparta.internship.user.entity;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private UserRole role;

    public static User create(Long id, String username, String encodedPassword, String nickname) {
        return User.builder()
                .id(id)
                .username(username)
                .password(encodedPassword)
                .nickname(nickname)
                .role(UserRole.USER)
                .build();
    }
    public void grantAdmin() {
        this.role = UserRole.ADMIN;
    }
    public String toAssignmentRoleString() {
        return (this.role == UserRole.ADMIN) ? "Admin" : "USER";
    }
}
