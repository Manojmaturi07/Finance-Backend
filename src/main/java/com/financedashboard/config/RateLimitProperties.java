package com.financedashboard.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.rate-limit")
public class RateLimitProperties {

    /** When false, the rate-limit filter is skipped. */
    private boolean enabled = true;

    /** Max HTTP requests per client IP per minute for protected API paths. */
    private int requestsPerMinute = 120;
}
