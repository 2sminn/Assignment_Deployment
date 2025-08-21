package com.sparta.internship.user.repository.adaptor;

import com.sparta.internship.user.entity.RefreshToken;
import com.sparta.internship.user.repository.port.RefreshTokenRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
    private final AtomicLong seq = new AtomicLong(0);
    private final ConcurrentMap<Long, RefreshToken> byId = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> idByUsername = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> idByToken = new ConcurrentHashMap<>();

    @Override
    public Optional<RefreshToken> findByUsername(String username) {
        Long id = idByUsername.get(username);
        return (id == null) ? Optional.empty() : Optional.ofNullable(byId.get(id));
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        Long id = idByToken.get(token);
        return (id == null) ? Optional.empty() : Optional.ofNullable(byId.get(id));
    }

    @Override
    public RefreshToken save(RefreshToken rt) {
        Long oldId = idByUsername.get(rt.getUsername());
        if (oldId != null) {
            RefreshToken old = byId.remove(oldId);
            if (old != null) {
                idByToken.remove(old.getToken());
            }
        }
        Long id = rt.getId();
        if (id == null) {
            id = seq.incrementAndGet();
            rt = RefreshToken.builder()
                    .id(id)
                    .username(rt.getUsername())
                    .token(rt.getToken())
                    .expiryDate(rt.getExpiryDate())
                    .revoked(rt.isRevoked())
                    .build();
        }
        byId.put(id, rt);
        idByUsername.put(rt.getUsername(), id);
        idByToken.put(rt.getToken(), id);
        return rt;
    }
}
