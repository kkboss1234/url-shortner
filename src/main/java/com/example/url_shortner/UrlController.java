package com.example.url_shortner;

import com.example.url_shortner.config.ShortenerProperties;
import com.example.url_shortner.dto.CreateShortUrlRequest;
import com.example.url_shortner.dto.ShortUrlResponse;
import com.example.url_shortner.error.ShortUrlNotFoundException;
import com.example.url_shortner.mapper.ShortUrlMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class UrlController {

    private final UrlService service;
    private final ShortenerProperties props;

    public UrlController(UrlService service, ShortenerProperties props) {
        this.service = service;
        this.props = props;
    }

    // Create
    @PostMapping("/urls")
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest req) {
        ShortUrl saved = service.create(req.targetUrl(), req.customCode());
        ShortUrlResponse body = ShortUrlMapper.toResponse(saved, props.baseUrl());
        return ResponseEntity
                .created(URI.create("/urls/" + saved.code() + "/info"))
                .body(body);
    }

    // List
    @GetMapping("/urls")
    public List<ShortUrlResponse> list(@RequestParam(required = false) String q) {
        return service.findAll(q).stream()
                .map(u -> ShortUrlMapper.toResponse(u, props.baseUrl()))
                .toList();
    }

    // Info
    @GetMapping("/urls/{code}/info")
    public ShortUrlResponse info(@PathVariable String code) {
        return ShortUrlMapper.toResponse(service.findByCode(code), props.baseUrl());
    }

    // Delete
    @DeleteMapping("/urls/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        if (service.delete(code)) {
            return ResponseEntity.noContent().build();
        }
        throw new ShortUrlNotFoundException(code);
    }

    // Redirect — keep this last so /urls/... routes are matched first
    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        ShortUrl url = service.redirectAndIncrement(code);
        return ResponseEntity
                .status(HttpStatus.FOUND)                         // 302
                .location(URI.create(url.targetUrl()))
                .build();
    }
}
