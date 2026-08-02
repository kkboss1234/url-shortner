package com.example.url_shortner.mapper;

import com.example.url_shortner.ShortUrl;
import com.example.url_shortner.dto.ShortUrlResponse;

public final class ShortUrlMapper {

    private ShortUrlMapper() { }   // no instances — utility class

    public static ShortUrlResponse toResponse(ShortUrl url, String baseUrl) {
        return new ShortUrlResponse(
                url.code(),
                baseUrl + "/" + url.code(),
                url.targetUrl(),
                url.clicks(),
                url.createdAt()
        );
    }
}
