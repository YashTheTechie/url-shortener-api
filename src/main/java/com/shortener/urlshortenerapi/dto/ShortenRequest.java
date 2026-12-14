package com.shortener.urlshortenerapi.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public class ShortenRequest {
    @NotBlank(message = "URL cannot be empty")
    @URL(message = "Invalid URL format (include http:// or https://)")
    private String originalUrl;

    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }
}