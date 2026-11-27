package com.project.url_shortener.service;

import org.springframework.stereotype.Service;
import com.project.url_shortener.repository.UrlRepository;
import com.project.url_shortener.entity.Url;
import com.project.url_shortener.helper.UrlShortener;

import java.util.List;


@Service
public class UrlShortenerService{
    private final UrlRepository urlRepository;
    private final UrlShortener urlShortener;

    private UrlShortenerService(UrlRepository urlRepository, UrlShortener urlShortener){
        this.urlRepository = urlRepository;
        this.urlShortener = urlShortener;
    }

    public Url createShortUrl(String url){
        String shortUrl;
        do {
            shortUrl = urlShortener.generateShortUrl();
        } while (urlRepository.existsByShortUrl(shortUrl));  
        Url newUrl = new Url();
        newUrl.setUrl(url);
        newUrl.setShortUrl(shortUrl);
        newUrl.setCreatedAt(java.time.LocalDateTime.now());
        newUrl.setUpdatedAt(java.time.LocalDateTime.now());
        return urlRepository.save(newUrl);
    }

    public Url getUrlById(Long id){
        return urlRepository.findById(id).orElseThrow(() -> new RuntimeException("URL not found"));
    }

    public List<Url> getAllUrls(){
        return urlRepository.findAll();
    }

    public Url getByShortUrl(String shortUrl){
        return urlRepository.findByShortUrl(shortUrl).orElseThrow(() -> new RuntimeException("URL not found"));
    }

    public Url updateUrl(Long id, String updatedUrl){
        Url existingUrl = urlRepository.findById(id).orElseThrow(() -> new RuntimeException("URL not found"));
        existingUrl.setUrl(updatedUrl);
        return urlRepository.save(existingUrl);
    }

    public Url updateByShortUrl(String shortUrl, String updatedUrl){
        Url existingUrl = urlRepository.findByShortUrl(shortUrl).orElseThrow(() -> new RuntimeException("URL not found"));
        existingUrl.setUrl(updatedUrl);
        existingUrl.setShortUrl(shortUrl);
        existingUrl.setUpdatedAt(java.time.LocalDateTime.now());
        return urlRepository.save(existingUrl);
    }

    public void deleteUrl(Long id){
        Url existingUrl = urlRepository.findById(id).orElseThrow(() -> new RuntimeException("URL not found."));
        urlRepository.delete(existingUrl);
    }

    public void deleteUrlByShortUrl(String shortUrl){
        Url existingUrl = urlRepository.findByShortUrl(shortUrl).orElseThrow(() -> new RuntimeException("URL not found."));
        urlRepository.delete(existingUrl);
    }


}

