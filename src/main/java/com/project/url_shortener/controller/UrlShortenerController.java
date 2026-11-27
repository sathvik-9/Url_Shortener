package com.project.url_shortener.controller;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.project.url_shortener.service.UrlShortenerService;
import com.project.url_shortener.entity.Url;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/urls")
public class UrlShortenerController {
    private final UrlShortenerService urlShortenerService;

    public UrlShortenerController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @PostMapping()
    public ResponseEntity<Url> createShortUrl(@Valid @RequestBody Url url) {
        Url createdUrl = urlShortenerService.createShortUrl(url.getUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUrl);
    }

    @GetMapping("/{shortUrl}")
    public ResponseEntity<Url> getOriginalUrl(@PathVariable String shortUrl) {
        Url fetchedUrl = urlShortenerService.getByShortUrl(shortUrl);
        return fetchedUrl != null ? ResponseEntity.ok(fetchedUrl) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{shortUrl}/stats")
    public ResponseEntity<Url> getUrlStats(@PathVariable String shortUrl) {
        Url urlStats = urlShortenerService.getByShortUrl(shortUrl);
        return ResponseEntity.ok(urlStats);
    }

    @GetMapping()
    public List<Url> getUrls() {
        return urlShortenerService.getAllUrls();
    }
    
    @PutMapping("/{shortUrl}")
    public ResponseEntity<Url> updateByShortUrl(@PathVariable String shortUrl, @RequestBody Url url) {
        Url updatedUrl = urlShortenerService.updateByShortUrl(shortUrl, url.getUrl());
        return ResponseEntity.ok(updatedUrl);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Url> deleteUrl(@PathVariable Long id) {
        urlShortenerService.deleteUrl(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(("/short/{shortUrl}"))
    public ResponseEntity<Url> deleteUrlByShortUrl(@PathVariable String shortUrl){
        urlShortenerService.deleteUrlByShortUrl(shortUrl);
        return ResponseEntity.noContent().build();
    }

}
