package in.co.devabhi.url_shortner.common.services;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import in.co.devabhi.url_shortner.common.dto.JwtTokens;
import in.co.devabhi.url_shortner.common.enums.JwtType;
import in.co.devabhi.url_shortner.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final CacheService cacheService;
    private final Logger logger = LoggerFactory.getLogger(JwtService.class);
    private String SECRET_KEY;
    private final long ACCESS_TOKEN_EXPIRE_TIME = Duration.ofMinutes(15).toMillis();
    private final long REFRESH_TOKEN_EXPIRE_TIME = Duration.ofDays(7).toMillis();
    private final String INVALIDATED_TOKEN_CACHE_KEY = "auth:invalidated-tokens:%s";

    public JwtService(@Value("${jwt.secret}") String jwtSecret, CacheService cacheService) {
        this.SECRET_KEY = jwtSecret;
        this.cacheService = cacheService;
    }

    private SecretKey getSignKey() {
        byte[] bytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(bytes);
    }

    private String generateToken(Map<String, Object> claims, User user, long expireTime) {
        return Jwts.builder().claims(claims).subject(user.getId().toString()).issuedAt(Date.from(Instant.now()))
                .expiration(new Date(System.currentTimeMillis() + expireTime)).id(UUID.randomUUID().toString())
                .signWith(getSignKey()).compact();
    }

    public JwtTokens createTokens(User user) {
        final Map<String, Object> accessTokenClaims = new HashMap<>();
        accessTokenClaims.put("user_id", user.getId());
        accessTokenClaims.put("user_email", user.getEmail());
        accessTokenClaims.put("user_verified", user.getEmailVerified());
        accessTokenClaims.put("user_name", user.getName());
        accessTokenClaims.put("jwt_type", JwtType.ACCESS_TOKEN);

        final Map<String, Object> refreshTokenClaims = new HashMap<>();
        refreshTokenClaims.put("user_id", user.getId());
        refreshTokenClaims.put("jwt_type", JwtType.REFRESH_TOKEN);

        final String accessToken = generateToken(accessTokenClaims, user, ACCESS_TOKEN_EXPIRE_TIME);
        final String refreshToken = generateToken(refreshTokenClaims, user, REFRESH_TOKEN_EXPIRE_TIME);
        return new JwtTokens(accessToken, refreshToken);
    }

    public boolean isTokenValid(String token) {
        try {
            final Claims claims = getTokenClaims(token);
            final String jti = claims.getId();
            if (jti == null || isTokenBlacklisted(token)) {
                logger.info("JWT Token either doesn't have jti or has been blacklisted.");
                return false;
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Claims getTokenClaims(String token) {
        return Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(token).getPayload();
    }

    private JwtType stringToJwtType(String type) {
        switch (type) {
            case "ACCESS_TOKEN":
                return JwtType.ACCESS_TOKEN;
            case "REFRESH_TOKEN":
                return JwtType.REFRESH_TOKEN;
            default:
                throw new IllegalArgumentException("Invalid JWT Type");
        }
    }

    public JwtType getTokenType(String token) {
        final Claims claims = getTokenClaims(token);
        final String receivedJWTType = (String) claims.get("jwt_type");
        return stringToJwtType(receivedJWTType);
    }

    public boolean isTokenOfGivenJwtType(String token, JwtType type) {
        return getTokenType(token) == type;
    }

    public String extractUserId(String token) {
        final Claims payload = getTokenClaims(token);
        return payload.getSubject();
    }

    public String extractJti(String token) {
        return getTokenClaims(token).getId();
    }

    public void blacklistToken(String token) {
        final Claims claims = getTokenClaims(token);
        final String jti = claims.getId();
        final String cacheKey = INVALIDATED_TOKEN_CACHE_KEY.formatted(jti);
        final long expireAt = claims.getExpiration().toInstant().toEpochMilli();
        cacheService.writeToCache(cacheKey, "true", expireAt);
    }

    /**
     * Checks if a JWT token has been blacklisted.
     * 
     * @param token JWT Token
     * @return boolean
     */
    public boolean isTokenBlacklisted(String token) {
        final String jti = extractJti(token);
        final String cacheKey = INVALIDATED_TOKEN_CACHE_KEY.formatted(jti);
        return cacheService.readFromCache(cacheKey) != null;
    }
}
