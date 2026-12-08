package com.clothingstore.framework.security;

import com.clothingstore.common.enums.ClientType;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * access token 的签发与解析，HS256，密钥来自 app.auth.jwt-secret。
 */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final JwtParser parser;
    private final AuthProperties properties;

    public JwtTokenProvider(AuthProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser().verifyWith(key).clockSkewSeconds(60).build();
    }

    public String createAccessToken(AuthUser user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.id()))
                .claim("nickname", user.nickname())
                .claim("ctype", user.clientType().name())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(properties.getAccessTtlSeconds())))
                .signWith(key)
                .compact();
    }

    public AuthUser parseAccessToken(String token) {
        try {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            return new AuthUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get("nickname", String.class),
                    ClientType.valueOf(claims.get("ctype", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
    }
}
