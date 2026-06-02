package com.example.urlShortener;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
public class UrlShortenerController {

    private final UrlShortenerService service;

    public UrlShortenerController(UrlShortenerService service) {
        this.service = service;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<ShortenResponse> shortenUrl(@Valid @RequestBody ShortenRequest request) {
        String shortKey = service.shortenUrl(request.getUrl());
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{key}")
                .buildAndExpand(shortKey)
                .toUriString();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ShortenResponse(shortUrl));
    }

    @GetMapping("/{shortKey}")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortKey) {
        String originalUrl = service.resolveOriginalUrl(shortKey);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", originalUrl)
                .build();
    }

    @GetMapping("/api/resolve/{shortKey}")
    public ResponseEntity<ShortenResponse> resolveShortKey(@PathVariable String shortKey) {
        String originalUrl = service.resolveOriginalUrl(shortKey);
        return ResponseEntity.ok(new ShortenResponse(originalUrl));
    }
}
