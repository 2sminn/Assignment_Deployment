package com.sparta.internship.security.userdetails;

import com.sparta.internship.user.entity.RefreshToken;
import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.RefreshTokenRepository;
import com.sparta.internship.user.repository.port.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Not Found " + username));
        return new UserDetailsImpl(user);
    }

    public UserDetails loadUserByRefreshToken(String refreshToken) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid Refresh Token"));
        User user = userRepository.findByUsername(storedToken.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found for Refresh Token"));
        return new UserDetailsImpl(user);
    }
}
