package com.design.url_shortner.entity;


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="url_mapping")
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique=true)
    private String shortCode;

    @Column(nullable=false)
    private String long_url;

    private LocalDateTime expiresAt;

    public UrlMapping() {

    }

    public UrlMapping(String shortCode, String long_url, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.long_url = long_url;
        this.expiresAt = expiresAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getLong_url() {
        return long_url;
    }

    public void setLong_url(String long_url) {
        this.long_url = long_url;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
