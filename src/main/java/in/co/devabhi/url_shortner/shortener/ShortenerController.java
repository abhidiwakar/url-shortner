package in.co.devabhi.url_shortner.shortener;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.devabhi.url_shortner.shortener.dto.request.ShortenerRequest;
import in.co.devabhi.url_shortner.shortener.dto.response.ShortenerResponse;
import in.co.devabhi.url_shortner.user.User;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/shortener")
public class ShortenerController {
    private final ShortenerService shortenerService;

    public ShortenerController(ShortenerService service) {
        this.shortenerService = service;
    }

    @PostMapping("/")
    public ShortenerResponse shortenUrl(@RequestBody @Valid ShortenerRequest request, Authentication authentication) {
        final User user = (User) authentication.getPrincipal();
        final String shortenedUrl = this.shortenerService.shortenUrl(request.getFullUrl(), user);
        return new ShortenerResponse(shortenedUrl);
    }

}
