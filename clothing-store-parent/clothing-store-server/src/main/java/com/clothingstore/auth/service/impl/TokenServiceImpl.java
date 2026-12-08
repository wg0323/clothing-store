package com.clothingstore.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.clothingstore.auth.service.TokenService;
import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.common.enums.ClientType;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.clothingstore.framework.security.AuthProperties;
import com.clothingstore.framework.security.AuthUser;
import com.clothingstore.framework.security.JwtTokenProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class TokenServiceImpl implements TokenService {

    private static final String REFRESH_KEY_PREFIX = "cs:auth:refresh:";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate redis;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthProperties authProperties;
    private final RedisScript<String> consumeRefreshScript;

    public TokenServiceImpl(StringRedisTemplate redis, JwtTokenProvider jwtTokenProvider,
                            AuthProperties authProperties) {
        this.redis = redis;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authProperties = authProperties;
        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/refresh_consume.lua")));
        script.setResultType(String.class);
        this.consumeRefreshScript = script;
    }

    @Override
    public TokenVO issue(Long userId, String nickname, ClientType clientType) {
        String accessToken = jwtTokenProvider.createAccessToken(new AuthUser(userId, nickname, clientType));
        String refreshToken = randomToken();
        String key = refreshKey(refreshToken);
        Map<String, String> values = Map.of(
                "userId", String.valueOf(userId),
                "clientType", clientType.name());
        redis.opsForHash().putAll(key, values);
        redis.expire(key, Duration.ofSeconds(authProperties.getRefreshTtlSeconds()));
        return new TokenVO(accessToken, refreshToken, authProperties.getAccessTtlSeconds());
    }

    @Override
    public RefreshSubject consumeRefresh(String rawToken) {
        String value = redis.execute(consumeRefreshScript, List.of(refreshKey(rawToken)));
        if (value == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        String[] parts = value.split("\\|", 2);
        return new RefreshSubject(Long.valueOf(parts[0]), ClientType.valueOf(parts[1]));
    }

    @Override
    public void revoke(String rawToken) {
        redis.delete(refreshKey(rawToken));
    }

    private String refreshKey(String rawToken) {
        return REFRESH_KEY_PREFIX + DigestUtil.sha256Hex(rawToken);
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
