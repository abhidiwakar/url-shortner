package in.co.devabhi.url_shortner.auth.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenResponse {
    private String accessToken;

    private String refreshToken;
}
