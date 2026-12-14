package com.shortener.urlshortenerapi.service;

import com.shortener.urlshortenerapi.dto.ShortenResponse;
import com.shortener.urlshortenerapi.entity.UrlMapping;
import com.shortener.urlshortenerapi.repository.UrlRepository;
import com.shortener.urlshortenerapi.util.Base62Encoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final Base62Encoder base62Encoder;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlService(UrlRepository urlRepository, Base62Encoder base62Encoder) {
        this.urlRepository = urlRepository;
        this.base62Encoder = base62Encoder;
    }

    @Transactional
    public ShortenResponse shortenUrl(String originalUrl) {
        Optional<UrlMapping> existing = urlRepository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            return mapToResponse(existing.get());
        }

        UrlMapping mapping = new UrlMapping();
        mapping.setOriginalUrl(originalUrl);
        UrlMapping saved = urlRepository.save(mapping);

        String shortCode = base62Encoder.encode(saved.getId());
        saved.setShortCode(shortCode);
        urlRepository.save(saved);

        return mapToResponse(saved);
    }

    @Transactional
    public String getOriginalUrlAndIncrement(String shortCode) {
        UrlMapping mapping = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));

        mapping.setClickCount(mapping.getClickCount() + 1);
        urlRepository.save(mapping);

        return mapping.getOriginalUrl();
    }

    public List<ShortenResponse> getAllUrls() {
        return urlRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ShortenResponse mapToResponse(UrlMapping mapping) {
        return new ShortenResponse(
                mapping.getOriginalUrl(),
                baseUrl + "/" + mapping.getShortCode(),
                mapping.getShortCode(),
                mapping.getClickCount(),
                mapping.getCreatedAt()
        );
    }
}