package com.rafael.portafolio.url_shortener.service;

import com.rafael.portafolio.url_shortener.entity.ShortUrl;
import com.rafael.portafolio.url_shortener.repository.ShortUrlRepository;
import com.rafael.portafolio.url_shortener.util.Base62;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Service
public class ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final StringRedisTemplate redisTemplate;

    public ShortUrlService(ShortUrlRepository shortUrlRepository,  StringRedisTemplate redisTemplate) {
        this.shortUrlRepository = shortUrlRepository;
        this.redisTemplate = redisTemplate;
    }

    public ShortUrl acortar(String originalUrl) {
        ShortUrl shortUrl = new ShortUrl(originalUrl);
        return shortUrlRepository.save(shortUrl);
    }

    public String resolver(String codigo) {
        String clave = "shorturl:" + codigo;
        String cacheada = redisTemplate.opsForValue().get(clave);

        if (cacheada != null) {
            redisTemplate.opsForValue().increment("clicks:" + codigo);
            return cacheada;
        } else {
            long id = Base62.decode(codigo);
            String originalUrl = shortUrlRepository.findById(id)
                    .map(ShortUrl::getOriginalUrl)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Codigo no encontrado"
                    ));
            redisTemplate.opsForValue().increment("clicks:" + codigo);
            redisTemplate.opsForValue().set(clave, originalUrl, Duration.ofHours(1));
            return originalUrl;
        }
    }

    public long contarClicks(String codigo){
        String valor = redisTemplate.opsForValue().get("clicks:" + codigo);
        if(valor == null){ return 0; }
        return Long.parseLong(valor);
    }
}
