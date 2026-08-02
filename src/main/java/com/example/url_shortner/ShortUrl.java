package com.example.url_shortner;

import java.time.Instant;

public record ShortUrl(
        String code,
        String targetUrl,
        long clicks,
        Instant createdAt
) {
}
