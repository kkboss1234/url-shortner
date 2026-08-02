package com.example.url_shortner.dto;

import java.time.Instant;

public record ShortUrlResponse(
        String code,
        String shortUrl,
        String targetUrl,
        long clicks,
        Instant createdAt
) { }
