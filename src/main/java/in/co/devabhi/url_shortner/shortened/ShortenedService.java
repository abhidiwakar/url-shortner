package in.co.devabhi.url_shortner.shortened;

import in.co.devabhi.url_shortner.shortener.ShortenerService;
import org.springframework.stereotype.Service;

@Service
public class ShortenedService {
    private final ShortenerService shortenerService;

    public ShortenedService(ShortenerService shortenerService) {
        this.shortenerService = shortenerService;

    }

    public String getFullUrlFromShortId(String shortId) {
        return shortenerService.getFullUrl(shortId);
    }
}
