package com.kdongd.witudy.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

// application.yml의 jwt.* 값을 묶어서 받는다.
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long accessTokenValiditySeconds,
        long refreshTokenValiditySeconds
) {
}
