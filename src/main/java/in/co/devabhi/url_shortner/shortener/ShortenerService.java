package in.co.devabhi.url_shortner.shortener;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import in.co.devabhi.url_shortner.common.exceptions.ResourceNotFoundException;
import in.co.devabhi.url_shortner.user.User;

@Service
public class ShortenerService {
    private final String shortUrlDomain;
    private final ShortenedUrlRepository repository;

    private String encodeId(Long id) {
        return Base64.getEncoder().encodeToString(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    private Long decodeId(String id) {
        try {
            final byte[] decodedBytes = Base64.getDecoder().decode(id);
            final String decoded = new String(decodedBytes, StandardCharsets.UTF_8);
            return Long.parseLong(decoded);
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                throw new ResourceNotFoundException("Invalid URL");
            }

            throw e;
        }
    }

    public ShortenerService(@Value("${custom_config.domain}") String domain, ShortenedUrlRepository repository) {
        this.repository = repository;
        this.shortUrlDomain = domain;
    }

    public String shortenUrl(String fullUrl, User user) {
        final ShortenedUrl shortenedUrl = new ShortenedUrl();
        shortenedUrl.setFullUrl(fullUrl);
        shortenedUrl.setUser(user);

        repository.save(shortenedUrl);
        final Long id = shortenedUrl.getId();
        final String base64EncodedId = encodeId(id);
        final String shortUrl = this.shortUrlDomain + "c/" + base64EncodedId;
        return shortUrl;
    }

    public String getFullUrl(String shortId) {
        final Long decodedId = decodeId(shortId);
        final ShortenedUrl shortenedUrl = repository.findById(decodedId)
                .orElseThrow(() -> new ResourceNotFoundException("URL Not Found!"));
        return shortenedUrl.getFullUrl();
    }
}
