package com.design.url_shortner.service;


import com.design.url_shortner.dto.ShortenRequest;
import com.design.url_shortner.entity.UrlMapping;
import com.design.url_shortner.repository.UrlRepository;
import com.design.url_shortner.util.Base62Encoder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final RedisTemplate<String, String> redisTemplate;


    public UrlService(UrlRepository urlRepository, RedisTemplate<String, String> redisTemplate) {
        this.urlRepository = urlRepository;
        this.redisTemplate = redisTemplate;
    }

    public String createShortUrl(ShortenRequest shortenRequest) {

        String shortCode;
        if(shortenRequest.getCustomAlias() != null) {
                if(urlRepository.existsByShortCode(shortenRequest.getCustomAlias())) {
                    throw new RuntimeException("Custom alias already exists");
                }
          shortCode = shortenRequest.getCustomAlias();
        }
        else{
            // 1️⃣ Save long URL first to get DB ID
            UrlMapping mapping = new UrlMapping();
            mapping.setLong_url(shortenRequest.getLongUrl());

            mapping = urlRepository.save(mapping);

            // 2️⃣ Generate short code using Base62
            shortCode = Base62Encoder.encode(mapping.getId());

            // 3️⃣ Update record with short code
            mapping.setShortCode(shortCode);

            mapping.setExpiresAt(calculateExpiry(shortenRequest.getExpiresInDays()));
            urlRepository.save(mapping);

            return shortCode;
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode(shortCode);
        mapping.setLong_url(shortenRequest.getLongUrl());
        mapping.setExpiresAt(calculateExpiry(shortenRequest.getExpiresInDays()));

        urlRepository.save(mapping);

        return shortCode;

    }

    private LocalDateTime calculateExpiry(Integer days) {

        int defaultDays = 7;

        if (days == null || days <= 0) {
            days = defaultDays;
        }

        return LocalDateTime.now().plusDays(days);
    }


    public String getLongUrl(String shortCode) {

        // 1️⃣ CHECK CACHE FIRST
        String cachedUrl = redisTemplate.opsForValue().get(shortCode);
        if (cachedUrl != null) {
            return cachedUrl;   // 🚀 FAST PATH
        }

        // 2️⃣ CACHE MISS → DB LOOKUP
        UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));

        // 3️⃣ EXPIRY CHECK
        if (mapping.getExpiresAt() != null &&
                mapping.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new RuntimeException("Link expired");
        }

        // 4️⃣ STORE IN REDIS WITH TTL
        long ttlSeconds = calculateTTL(mapping.getExpiresAt());
        redisTemplate.opsForValue()
                .set(shortCode, mapping.getLong_url(), ttlSeconds, TimeUnit.SECONDS);

        return mapping.getLong_url();
    }

    private long calculateTTL(LocalDateTime expiresAt) {

        if (expiresAt == null) {
            return 7 * 24 * 60 * 60; // default 7 days
        }

        long seconds = Duration.between(LocalDateTime.now(), expiresAt).getSeconds();
        return Math.max(seconds, 0);
    }


}
