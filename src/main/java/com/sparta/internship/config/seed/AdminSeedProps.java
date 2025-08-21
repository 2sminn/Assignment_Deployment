
package com.sparta.internship.config.seed;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap.admin")
public record AdminSeedProps(
        boolean enabled,
        String username,
        String password,
        String nickname
) {}
