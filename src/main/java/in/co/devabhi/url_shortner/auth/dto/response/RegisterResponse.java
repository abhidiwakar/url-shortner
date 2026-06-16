package in.co.devabhi.url_shortner.auth.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterResponse {
    private Long id;

    private String name;

    private String email;
}
