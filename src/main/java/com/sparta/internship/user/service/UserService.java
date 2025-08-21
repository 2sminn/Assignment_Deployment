package com.sparta.internship.user.service;

import com.sparta.internship.user.dto.response.AdminGrantResponse;
import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public AdminGrantResponse grantAdminById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));
        user.grantAdmin();
        userRepository.save(user);
        log.info("사용자 {}(id={})의 권한이 ADMIN으로 변경되었습니다.", user.getUsername(), user.getId());
        return AdminGrantResponse.from(user);
    }
}
