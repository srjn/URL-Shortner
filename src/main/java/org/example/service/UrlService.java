package org.example.service;

import org.example.model.UrlMapping;
import org.example.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Optional;

@Service
public class UrlService {
    private final UrlMappingRepository repo;
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    public UrlService(UrlMappingRepository repo) {
        this.repo = repo;
    }

    public String shorten(String original, String baseUrl) {
        String normalized = normalizeUrl(original);
        UrlMapping mapping = new UrlMapping(normalized);
        mapping = repo.save(mapping); // get generated ID
        String code = encode(mapping.getId());
        return baseUrl + "/" + code;
    }

    @Transactional
    public Optional<String> resolve(String code) {
        Long id = decode(code);
        return repo.findById(id).map(m -> {
            m.setVisits(m.getVisits() + 1);
            return m.getOriginalUrl();
        });
    }

    private String normalizeUrl(String url) {
        try {
            URL u = new URL(url);
            return u.toString();
        } catch (MalformedURLException e) {
            // try adding http://
            try {
                URL u = new URL("http://" + url);
                return u.toString();
            } catch (MalformedURLException ex) {
                throw new IllegalArgumentException("Invalid URL");
            }
        }
    }

    private String encode(Long num) {
        StringBuilder sb = new StringBuilder();
        if (num == 0) return String.valueOf(ALPHABET.charAt(0));
        while (num > 0) {
            int rem = (int)(num % BASE);
            sb.append(ALPHABET.charAt(rem));
            num /= BASE;
        }
        return sb.reverse().toString();
    }

    private Long decode(String code) {
        long num = 0;
        for (int i = 0; i < code.length(); i++) {
            num = num * BASE + ALPHABET.indexOf(code.charAt(i));
        }
        return num;
    }
}
