package com.example.url_shortner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.short")
public record ShortenerProperties(
        String baseUrl,
        int codeLength,
        String alphabet,
        int maxGenerationAttempts
) { }
