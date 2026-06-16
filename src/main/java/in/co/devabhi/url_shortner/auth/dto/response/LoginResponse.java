package in.co.devabhi.url_shortner.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private Long id;

    private String name;

    private String email;

    private String accessToken;

    private String refreshToken;
}
