package com.sparta.internship.user.dto.response;

import com.sparta.internship.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SignupResponseDto {
    private String username;
    private String nickname;
    private List<RoleDto> roles;

    @Getter
    @AllArgsConstructor
    public static class RoleDto {
        private String role;
    }

    public static SignupResponseDto from(User user) {
        String display = (user.getRole().name().equals("ADMIN")) ? "Admin" : "USER";
        return new SignupResponseDto(
                user.getUsername(),
                user.getNickname(),
                List.of(new RoleDto(display)));
    }
}
