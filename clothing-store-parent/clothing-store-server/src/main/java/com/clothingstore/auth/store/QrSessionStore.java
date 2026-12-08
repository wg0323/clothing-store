package com.clothingstore.auth.store;

import com.clothingstore.auth.enums.QrStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 二维码会话在 Redis 中的唯一入口：状态迁移全部由 Lua 原子完成。
 */
@Component
public class QrSessionStore {

    public enum Transition {
        OK,
        NOT_FOUND,
        FORBIDDEN,
        SCANNED_BY_OTHER,
        STATE_CONFLICT
    }

    public record ExchangeResult(Transition transition, Long userId) {
    }

    public record QrSession(QrStatus status, String secretHash, Long userId, String device, String scanIp,
                            String webAgent, String webIp, long ttlMillis) {
    }

    private static final String KEY_PREFIX = "cs:auth:qr:";

    private final StringRedisTemplate redis;
    private final RedisScript<Long> createScript;
    private final RedisScript<Long> scanScript;
    private final RedisScript<Long> confirmScript;
    private final RedisScript<Long> cancelScript;
    private final RedisScript<String> exchangeScript;

    public QrSessionStore(StringRedisTemplate redis) {
        this.redis = redis;
        this.createScript = longScript("lua/qr_create.lua");
        this.scanScript = longScript("lua/qr_scan.lua");
        this.confirmScript = longScript("lua/qr_confirm.lua");
        this.cancelScript = longScript("lua/qr_cancel.lua");
        this.exchangeScript = stringScript("lua/qr_exchange.lua");
    }

    public void create(String ticket, String secretHash, String webAgent, String webIp, Duration ttl) {
        redis.execute(createScript, List.of(key(ticket)),
                secretHash, webAgent, webIp, String.valueOf(ttl.toMillis()));
    }

    public QrSession read(String ticket) {
        String key = key(ticket);
        Map<Object, Object> entries = redis.opsForHash().entries(key);
        if (entries.isEmpty()) {
            return null;
        }
        Long ttl = redis.getExpire(key, TimeUnit.MILLISECONDS);
        if (ttl == null || ttl < 0) {
            return null;
        }
        String status = (String) entries.get("status");
        String userId = (String) entries.get("userId");
        return new QrSession(
                status == null ? null : QrStatus.valueOf(status),
                (String) entries.get("secretHash"),
                userId == null ? null : Long.valueOf(userId),
                (String) entries.get("device"),
                (String) entries.get("scanIp"),
                (String) entries.get("webAgent"),
                (String) entries.get("webIp"),
                ttl);
    }

    public Transition scan(String ticket, Long userId, String device, String scanIp) {
        Long code = redis.execute(scanScript, List.of(key(ticket)),
                String.valueOf(userId), device, scanIp);
        return mapTransition(code, false);
    }

    public Transition confirm(String ticket, Long userId, Duration confirmTtl) {
        Long code = redis.execute(confirmScript, List.of(key(ticket)),
                String.valueOf(userId), String.valueOf(confirmTtl.toMillis()));
        return mapTransition(code, false);
    }

    public Transition cancel(String ticket, Long userId) {
        Long code = redis.execute(cancelScript, List.of(key(ticket)), String.valueOf(userId));
        return mapTransition(code, true);
    }

    public ExchangeResult exchange(String ticket, String secretHash) {
        String result = redis.execute(exchangeScript, List.of(key(ticket)), secretHash);
        if (result == null) {
            return new ExchangeResult(Transition.STATE_CONFLICT, null);
        }
        return switch (result) {
            case "-1" -> new ExchangeResult(Transition.NOT_FOUND, null);
            case "-3" -> new ExchangeResult(Transition.STATE_CONFLICT, null);
            case "-4" -> new ExchangeResult(Transition.FORBIDDEN, null);
            default -> new ExchangeResult(Transition.OK, Long.valueOf(result));
        };
    }

    private Transition mapTransition(Long code, boolean cancel) {
        if (code == null) {
            return Transition.STATE_CONFLICT;
        }
        return switch (code.intValue()) {
            case 1, 0 -> Transition.OK;
            case -1 -> Transition.NOT_FOUND;
            case -2 -> cancel ? Transition.FORBIDDEN : Transition.SCANNED_BY_OTHER;
            case -4 -> Transition.FORBIDDEN;
            default -> Transition.STATE_CONFLICT;
        };
    }

    private String key(String ticket) {
        return KEY_PREFIX + ticket;
    }

    private RedisScript<Long> longScript(String path) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource(path)));
        script.setResultType(Long.class);
        return script;
    }

    private RedisScript<String> stringScript(String path) {
        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource(path)));
        script.setResultType(String.class);
        return script;
    }
}
