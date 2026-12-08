package com.clothingstore.auth.store;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * 固定窗口计数，INCR 与 PEXPIRE 在 Lua 内一次完成，避免计数键永久驻留。
 */
@Component
public class RateLimitStore {

    private final StringRedisTemplate redis;
    private final RedisScript<Long> incrementScript;

    public RateLimitStore(StringRedisTemplate redis) {
        this.redis = redis;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/rate_limit_incr.lua")));
        script.setResultType(Long.class);
        this.incrementScript = script;
    }

    public long increment(String key, Duration window) {
        Long count = redis.execute(incrementScript, List.of(key), String.valueOf(window.toMillis()));
        return count == null ? 0 : count;
    }

    public long get(String key) {
        String value = redis.opsForValue().get(key);
        return value == null ? 0 : Long.parseLong(value);
    }

    public boolean tryAcquire(String key, int limit, Duration window) {
        return increment(key, window) <= limit;
    }

    public void reset(String key) {
        redis.delete(key);
    }
}
