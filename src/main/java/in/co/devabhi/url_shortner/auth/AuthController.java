package in.co.devabhi.url_shortner.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.devabhi.url_shortner.auth.dto.request.LoginRequest;
import in.co.devabhi.url_shortner.auth.dto.request.RefreshTokenRequest;
import in.co.devabhi.url_shortner.auth.dto.request.RegisterRequest;
import in.co.devabhi.url_shortner.auth.dto.response.LoginResponse;
import in.co.devabhi.url_shortner.auth.dto.response.RefreshTokenResponse;
import in.co.devabhi.url_shortner.auth.dto.response.RegisterResponse;
import in.co.devabhi.url_shortner.common.dto.JwtTokens;
import in.co.devabhi.url_shortner.common.exceptions.BadRequestException;
import in.co.devabhi.url_shortner.common.exceptions.ForbiddenException;
import in.co.devabhi.url_shortner.common.exceptions.ResourceNotFoundException;
import in.co.devabhi.url_shortner.common.services.CacheService;
import in.co.devabhi.url_shortner.common.services.JwtService;
import in.co.devabhi.url_shortner.user.User;
import in.co.devabhi.url_shortner.user.UserService;
import jakarta.validation.Valid;

@RequestMapping("/api/auth")
@RestController()
public class AuthController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder, JwtService jwtService,
            CacheService cacheService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    private boolean canLogin(User user) {
        if (!user.getIsActive()) {
            throw new ForbiddenException("Your account is inactive!");
        }

        if (!user.getEmailVerified()) {
            throw new ForbiddenException("Please verify your email before login.");
        }

        return true;
    }

    @PostMapping("/register")
    public RegisterResponse registerUser(@RequestBody @Valid RegisterRequest request) {
        final String name = request.getName();
        final String email = request.getEmail();
        final String password = request.getPassword();
        final String encodedPassword = this.passwordEncoder.encode(password);
        final boolean doesEmailExist = userService.existByEmail(email.toLowerCase());

        if (doesEmailExist) {
            throw new ResourceNotFoundException("Email already exists! Please sign in instead.");
        }

        final User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        this.userService.createUser(user);

        final RegisterResponse response = new RegisterResponse();
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setId(user.getId());

        return response;
    }

    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody @Valid LoginRequest request) {
        final String email = request.getEmail();
        final String password = request.getPassword();

        final User user = userService.getMeByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email/password"));

        final String storedPassword = user.getPassword();

        if (!passwordEncoder.matches(password, storedPassword)) {
            throw new ResourceNotFoundException("Invalid email/password");
        }

        // Check if user can login. No need to get result cause if user can not login,
        // it will throw exception.
        canLogin(user);

        final JwtTokens jwtTokens = jwtService.createTokens(user);
        final LoginResponse loginResponse = new LoginResponse();
        loginResponse.setId(user.getId());
        loginResponse.setName(user.getName());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setAccessToken(jwtTokens.accessToken());
        loginResponse.setRefreshToken(jwtTokens.refreshToken());

        return loginResponse;

    }

    @PostMapping("/refresh")
    public RefreshTokenResponse refreshToken(@RequestBody @Valid RefreshTokenRequest request) {
        final String refreshToken = request.getRefreshToken();
        final String userId = jwtService.extractUserId(refreshToken);
        final User user = userService.getMe(Long.parseLong(userId))
                .orElseThrow(() -> new BadRequestException("User doesn't exist!"));

        canLogin(user);

        final JwtTokens tokens = jwtService.createTokens(user);
        final RefreshTokenResponse tokenResponse = new RefreshTokenResponse();
        tokenResponse.setAccessToken(tokens.accessToken());
        tokenResponse.setRefreshToken(tokens.refreshToken());

        // Blacklist old token
        jwtService.blacklistToken(refreshToken);
        return tokenResponse;

    }

}
