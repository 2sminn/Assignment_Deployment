package com.sparta.internship.user.repository.adaptor;

import com.sparta.internship.user.entity.User;
import com.sparta.internship.user.repository.port.UserRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryUserRepository implements UserRepository {
    private final AtomicLong seq = new AtomicLong(0);
    private final ConcurrentMap<Long, User> byId = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> idByUsername = new ConcurrentHashMap<>();

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Long id = idByUsername.get(username);
        return (id == null) ? Optional.empty() : Optional.ofNullable(byId.get(id));
    }

    @Override
    public boolean existsByUsername(String username) {
        return idByUsername.containsKey(username);
    }

    @Override
    public User save(User user) {
        Long id = user.getId();
        if (id == null) {
            id = seq.incrementAndGet();
            user = User.builder()
                    .id(id)
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .nickname(user.getNickname())
                    .role(user.getRole())
                    .build();
        }
        byId.put(id, user);
        idByUsername.put(user.getUsername(), id);
        return user;
    }
}
