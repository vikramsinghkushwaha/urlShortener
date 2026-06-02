package com.example.urlShortener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ConsistentHashRing hashRing;
    private final Duration cacheTtl;

    public UrlShortenerService(UrlMappingRepository repository,
                               RedisTemplate<String, String> redisTemplate,
                               ConsistentHashRing hashRing,
                               @Value("${shortener.cache.ttl-seconds:300}") long cacheTtlSeconds) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
        this.hashRing = hashRing;
        this.cacheTtl = Duration.ofSeconds(cacheTtlSeconds);
    }

    public String shortenUrl(String originalUrl) {
        UrlMapping mapping = new UrlMapping(originalUrl);
        mapping.setNode(hashRing.getNodeForKey(originalUrl));
        mapping = repository.save(mapping);

        String shortKey = Base62Encoder.encode(mapping.getId());
        String node = hashRing.getNodeForKey(shortKey);
        mapping.setShortKey(shortKey);
        mapping.setNode(node);
        repository.save(mapping);

        redisTemplate.opsForValue().set(shortKey, originalUrl, cacheTtl);
        return shortKey;
    }

    public String resolveOriginalUrl(String shortKey) {
        String cachedUrl = redisTemplate.opsForValue().get(shortKey);
        if (cachedUrl != null) {
            return cachedUrl;
        }

        UrlMapping mapping = repository.findByShortKey(shortKey)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Short URL not found"));

        redisTemplate.opsForValue().set(shortKey, mapping.getOriginalUrl(), cacheTtl);
        return mapping.getOriginalUrl();
    }
}
