package com.financedashboard.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security.jwt")
public class JwtProperties {

    /** When false, HTTP Basic authentication is used instead of JWT. */
    private boolean enabled = true;

    private String secret;
    private long expirationMs = 86400000L;
}
