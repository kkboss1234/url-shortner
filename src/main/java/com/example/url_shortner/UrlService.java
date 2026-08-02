package com.example.url_shortner;

import com.example.url_shortner.config.ShortenerProperties;
import com.example.url_shortner.error.CodeAlreadyTakenException;
import com.example.url_shortner.error.CodeGenerationFailedException;
import com.example.url_shortner.error.ShortUrlNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UrlService {

    private static final Logger log = LoggerFactory.getLogger(UrlService.class);

    private final Map<String, ShortUrl> store = new ConcurrentHashMap<>();
    private final CodeGenerator generator;
    private final ShortenerProperties props;

    public UrlService(CodeGenerator generator, ShortenerProperties props) {
        this.generator = generator;
        this.props = props;
    }

    public ShortUrl create(String targetUrl, String customCode) {
        String code = (customCode != null && !customCode.isBlank())
                ? claimCustomCode(customCode)
                : generateUniqueCode();

        ShortUrl url = new ShortUrl(code, targetUrl, 0, Instant.now());
        store.put(code, url);
        log.info("Created short url code={} target='{}'", code, targetUrl);
        return url;
    }

    public ShortUrl findByCode(String code) {
        log.debug("Looking up short url code={}", code);
        ShortUrl url = store.get(code);
        if (url == null) {
            throw new ShortUrlNotFoundException(code);
        }
        return url;
    }

    public ShortUrl redirectAndIncrement(String code) {
        ShortUrl current = findByCode(code);
        ShortUrl updated = new ShortUrl(
                current.code(),
                current.targetUrl(),
                current.clicks() + 1,
                current.createdAt()
        );
        store.put(code, updated);
        log.info("Redirected code={} target='{}' clicks={}",
                code, updated.targetUrl(), updated.clicks());
        return updated;
    }

    public List<ShortUrl> findAll(String query) {
        return store.values().stream()
                .filter(u -> query == null
                        || u.code().toLowerCase().contains(query.toLowerCase())
                        || u.targetUrl().toLowerCase().contains(query.toLowerCase()))
                .sorted(Comparator.comparing(ShortUrl::createdAt).reversed())
                .toList();
    }

    public boolean delete(String code) {
        boolean removed = store.remove(code) != null;
        if (removed) {
            log.info("Deleted short url code={}", code);
        }
        return removed;
    }

    private String claimCustomCode(String code) {
        if (store.containsKey(code)) {
            throw new CodeAlreadyTakenException(code);
        }
        return code;
    }

    private String generateUniqueCode() {
        for (int i = 0; i < props.maxGenerationAttempts(); i++) {
            String candidate = generator.generate();
            if (!store.containsKey(candidate)) {
                return candidate;
            }
        }
        throw new CodeGenerationFailedException();
    }
}
