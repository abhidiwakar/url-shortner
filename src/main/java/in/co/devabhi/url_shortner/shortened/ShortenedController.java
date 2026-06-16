package in.co.devabhi.url_shortner.shortened;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/c")
public class ShortenedController {
    private final ShortenedService shortenedService;

    ShortenedController(ShortenedService shortenedService) {
        this.shortenedService = shortenedService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> redirectToFullUrl(@PathVariable String id) {
        final String fullUrl = shortenedService.getFullUrlFromShortId(id);
        final URI redirectUri = URI.create(fullUrl);
        return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY).location(redirectUri).build();
    }

}
