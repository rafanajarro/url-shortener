package com.rafael.portafolio.url_shortener.controller;

import com.rafael.portafolio.url_shortener.dto.CreateShortUrlRequest;
import com.rafael.portafolio.url_shortener.dto.ShortUrlResponse;
import com.rafael.portafolio.url_shortener.dto.StatsResponse;
import com.rafael.portafolio.url_shortener.entity.ShortUrl;
import com.rafael.portafolio.url_shortener.service.ShortUrlService;
import com.rafael.portafolio.url_shortener.util.Base62;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class ShortUrlController {

    private final ShortUrlService shortUrlService;

    private final String baseUrl;

    public ShortUrlController(ShortUrlService shortUrlService,
                              @Value("${app.base-url}") String baseUrl) {
        this.shortUrlService = shortUrlService;
        this.baseUrl = baseUrl;
    }

    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@RequestBody CreateShortUrlRequest request) {
        ShortUrl creado = shortUrlService.acortar(request.url());
        String codigo = Base62.encode(creado.getId());
        String shortUrl = baseUrl + codigo;
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ShortUrlResponse(shortUrl));
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Void> redirigir(@PathVariable String codigo) {
        String originalUrl = shortUrlService.resolver(codigo);
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/{codigo}/stats")
    public ResponseEntity<StatsResponse> stats(@PathVariable String codigo) {
        long clicks = shortUrlService.contarClicks(codigo);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new StatsResponse(codigo, clicks));
    }

}
