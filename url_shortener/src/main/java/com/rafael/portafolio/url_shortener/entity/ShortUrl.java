package com.rafael.portafolio.url_shortener.entity;

import jakarta.persistence.*;
import org.springframework.expression.spel.ast.Identifier;

@Entity
@Table(name = "short_urls")
public class ShortUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    protected ShortUrl() {
    }

    public ShortUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}
