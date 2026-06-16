package in.co.devabhi.url_shortner.auth.dto.request;

import in.co.devabhi.url_shortner.common.annotations.IsValidJwt;
import in.co.devabhi.url_shortner.common.enums.JwtType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class RefreshTokenRequest {
    @NotBlank
    @IsValidJwt(jwtType = JwtType.REFRESH_TOKEN)
    private String refreshToken;
}
