package com.sparta.internship.user.controller;

import com.sparta.internship.security.aop.RoleCheck;
import com.sparta.internship.user.dto.response.AdminGrantResponse;
import com.sparta.internship.user.entity.UserRole;
import com.sparta.internship.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
@Tag(name = "관리자 API", description = "관리자 관련 API")
public class AdminController {

    private final UserService userService;

    @Operation(summary = "역할 권한 승격", description = "USER의 권한을 승격시킵니다.")
    @ApiResponse(responseCode = "200", description = "권한 승격 성공")
    @RoleCheck({UserRole.ADMIN})
    @PatchMapping("/users/{userId}/roles")
    public ResponseEntity<AdminGrantResponse> grantAdmin(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.grantAdminById(userId));
    }
}
