package com.design.url_shortner.controller;


import com.design.url_shortner.dto.ShortenRequest;
import com.design.url_shortner.service.UrlService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/")
    public String home() {
        return "URL Shortener Service is running";
    }

    // CREATE SHORT URL
    @PostMapping("/shorten")
    public String shorten(@RequestBody ShortenRequest request) {
        return urlService.createShortUrl(request);
    }

    @GetMapping("/{shortUrl}")
    public void redirect(@PathVariable String shortUrl,
                         HttpServletResponse response) throws IOException {

        String longUrl = urlService.getLongUrl(shortUrl);
        response.sendRedirect(longUrl);
    }

    @GetMapping("/ping")
    public String ping() {
        return "Instance is UP";
    }

}

