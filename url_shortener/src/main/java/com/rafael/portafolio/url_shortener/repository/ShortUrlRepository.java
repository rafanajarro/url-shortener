package com.rafael.portafolio.url_shortener.repository;

import com.rafael.portafolio.url_shortener.entity.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
}
