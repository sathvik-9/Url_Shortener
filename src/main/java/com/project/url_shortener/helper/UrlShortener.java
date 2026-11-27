package com.project.url_shortener.helper;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

@Component 
public class UrlShortener {
    private static final String Characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int ShortUrlLength = 7;
    private final SecureRandom random = new SecureRandom();

    public String generateShortUrl() {
        StringBuilder shortUrl = new StringBuilder();
        for(int i=0; i<ShortUrlLength; i++){
            int index = random.nextInt(Characters.length());
            shortUrl.append(Characters.charAt(index));
        }
        return shortUrl.toString();
    }
}
