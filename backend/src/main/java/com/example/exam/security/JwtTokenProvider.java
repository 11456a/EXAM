package com.example.exam.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * JWT 签发/校验 + Redis 令牌失效黑名单
 */
@Component
public class JwtTokenProvider {

    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    @Value("${app.jwt.secret}")
    private String secret;
    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    private final RedisTemplate<String, Object> redisTemplate;

    public JwtTokenProvider(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** 签发令牌，jti 作为唯一标识，用于失效控制 */
    public String createToken(Long userId, String username, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationMs);
        String jti = java.util.UUID.randomUUID().toString();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .id(jti)
                .issuedAt(now)
                .expiration(exp)
                .signWith(key())
                .compact();
    }

    /** 解析并校验令牌；失效黑名单中的令牌直接拒绝 */
    public Claims parseToken(String token) {
        if (isBlacklisted(token)) {
            throw new io.jsonwebtoken.JwtException("令牌已失效");
        }
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
    }

    /** 令牌失效：将 jti 写入 Redis 黑名单，过期时间 = 令牌剩余有效期 */
    public void invalidate(String token) {
        Claims claims = parseToken(token);
        long remaining = claims.getExpiration().getTime() - System.currentTimeMillis();
        if (remaining > 0) {
            redisTemplate.opsForValue().set(BLACKLIST_PREFIX + claims.getId(), "1", remaining, TimeUnit.MILLISECONDS);
        }
    }

    private boolean isBlacklisted(String token) {
        try {
            String jti = Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getId();
            return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jti));
        } catch (Exception e) {
            return false;
        }
    }
}
