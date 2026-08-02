package com.example.url_shortner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateShortUrlRequest(

        @NotBlank(message = "targetUrl must not be blank")
        @Pattern(regexp = "^https?://.+", message = "targetUrl must start with http:// or https://")
        String targetUrl,

        @Pattern(
                regexp = "^[A-Za-z0-9_-]{3,20}$",
                message = "customCode must be 3-20 chars of letters, digits, _ or -"
        )
        String customCode
) { }
