package com.sparta.internship.config.seed;

import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.entity.UserRole;
import com.sparta.internship.user.repository.port.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(AdminSeedProps.class)
public class BootstrapAdmin {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminSeedProps props;

    @Bean
    CommandLineRunner seedAdmin() {
        return args -> {
            if (!props.enabled()) return; // 꺼져 있으면 아무 것도 안 함
            if (userRepository.existsByUsername(props.username())) return;

            User admin = User.builder()
                    .id(null)
                    .username(props.username())
                    .password(passwordEncoder.encode(props.password()))
                    .nickname(props.nickname())
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
        };
    }
}
