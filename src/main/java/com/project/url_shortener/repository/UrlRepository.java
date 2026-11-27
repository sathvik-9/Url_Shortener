package com.project.url_shortener.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.url_shortener.entity.Url;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long>{
    Optional<Url> findByShortUrl(String shortUrl);
    boolean existsByShortUrl(String shortUrl);
}