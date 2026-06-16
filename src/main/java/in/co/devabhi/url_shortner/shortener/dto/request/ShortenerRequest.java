package in.co.devabhi.url_shortner.shortener.dto.request;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ShortenerRequest {
    @NotBlank
    @URL
    private String fullUrl;
}
