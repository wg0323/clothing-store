package com.clothingstore.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.clothingstore.auth.config.QrProperties;
import com.clothingstore.auth.enums.LoginType;
import com.clothingstore.auth.enums.QrStatus;
import com.clothingstore.auth.model.QrExchangeResult;
import com.clothingstore.auth.service.LoginLogService;
import com.clothingstore.auth.service.QrLoginService;
import com.clothingstore.auth.store.QrSessionStore;
import com.clothingstore.auth.store.QrSessionStore.ExchangeResult;
import com.clothingstore.auth.store.QrSessionStore.QrSession;
import com.clothingstore.auth.store.QrSessionStore.Transition;
import com.clothingstore.auth.store.RateLimitStore;
import com.clothingstore.auth.support.AuthClients;
import com.clothingstore.auth.vo.QrScanVO;
import com.clothingstore.auth.vo.QrSessionCreatedVO;
import com.clothingstore.auth.vo.QrStatusVO;
import com.clothingstore.common.enums.ClientType;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.service.UserService;
import com.example.auth.core.model.AuthPrincipal;
import com.example.auth.core.model.LoginResult;
import com.example.auth.core.session.AuthLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class QrLoginServiceImpl implements QrLoginService {

    private static final String CREATE_LIMIT_PREFIX = "cs:auth:ratelimit:qr-create:";
    private static final String EXCHANGE_LIMIT_PREFIX = "cs:auth:ratelimit:qr-exchange:";
    private static final int CREATE_LIMIT = 20;
    private static final int EXCHANGE_FAILURE_LIMIT = 5;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final QrSessionStore sessionStore;
    private final RateLimitStore rateLimitStore;
    private final QrProperties qrProperties;
    private final UserService userService;
    private final AuthLoginService authLoginService;
    private final LoginLogService loginLogService;

    @Override
    public QrSessionCreatedVO create(String ip, String userAgent) {
        if (!rateLimitStore.tryAcquire(CREATE_LIMIT_PREFIX + ip, CREATE_LIMIT, WINDOW)) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "获取二维码过于频繁，请稍后再试");
        }
        String ticket = randomToken(24);
        String secret = randomToken(32);
        sessionStore.create(ticket, DigestUtil.sha256Hex(secret), describeUserAgent(userAgent), maskIp(ip),
                Duration.ofSeconds(qrProperties.getTtlSeconds()));
        String qrContent = qrProperties.getWebBaseUrl() + "/login?qr=" + ticket;
        return new QrSessionCreatedVO(ticket, secret, qrContent,
                qrProperties.getTtlSeconds(), qrProperties.getPollIntervalMs());
    }

    @Override
    public QrStatusVO status(String ticket, String secret) {
        QrSession session = requireSession(ticket);
        verifySecret(session, secret);
        String nickname = null;
        if (session.status() == QrStatus.CONFIRMED && session.userId() != null) {
            UserDO user = userService.requireById(session.userId());
            nickname = user.getNickname();
        }
        return new QrStatusVO(session.status() == null ? null : session.status().name(),
                (int) (session.ttlMillis() / 1000), session.device(), nickname);
    }

    @Override
    public QrScanVO scan(String ticket, Long userId, String device, String ip) {
        throwIfNotOk(sessionStore.scan(ticket, userId, device, ip));
        QrSession session = requireSession(ticket);
        return new QrScanVO(session.webAgent(), session.webIp(), (int) (session.ttlMillis() / 1000));
    }

    @Override
    public void confirm(String ticket, Long userId) {
        throwIfNotOk(sessionStore.confirm(ticket, userId,
                Duration.ofSeconds(qrProperties.getConfirmTtlSeconds())));
    }

    @Override
    public void cancel(String ticket, Long userId) {
        throwIfNotOk(sessionStore.cancel(ticket, userId));
    }

    @Override
    public QrExchangeResult exchange(String ticket, String secret, String ip, String userAgent) {
        if (!StringUtils.hasText(secret)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        String limitKey = EXCHANGE_LIMIT_PREFIX + ticket;
        if (rateLimitStore.get(limitKey) >= EXCHANGE_FAILURE_LIMIT) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "兑换尝试次数过多，请重新获取二维码");
        }
        ExchangeResult result = sessionStore.exchange(ticket, DigestUtil.sha256Hex(secret));
        if (result.transition() == Transition.FORBIDDEN) {
            rateLimitStore.increment(limitKey, WINDOW);
        }
        throwIfNotOk(result.transition());

        UserDO user = userService.requireById(result.userId());
        LoginResult login = authLoginService.loginVerified(
                AuthPrincipal.of(user.getId(), user.getNickname()),
                AuthClients.WEB, null, ip, userAgent, user.getUsername());
        loginLogService.record(user.getId(), ClientType.WEB, LoginType.QR, true, null, ip, userAgent);
        return new QrExchangeResult(userService.toVO(user), login.tokens());
    }

    private QrSession requireSession(String ticket) {
        QrSession session = sessionStore.read(ticket);
        if (session == null) {
            throw new BizException(ErrorCode.QR_NOT_FOUND);
        }
        return session;
    }

    private void verifySecret(QrSession session, String secret) {
        if (!StringUtils.hasText(secret) || !DigestUtil.sha256Hex(secret).equals(session.secretHash())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
    }

    private void throwIfNotOk(Transition transition) {
        switch (transition) {
            case NOT_FOUND -> throw new BizException(ErrorCode.QR_NOT_FOUND);
            case SCANNED_BY_OTHER -> throw new BizException(ErrorCode.QR_SCANNED_BY_OTHER);
            case FORBIDDEN -> throw new BizException(ErrorCode.FORBIDDEN);
            case STATE_CONFLICT -> throw new BizException(ErrorCode.QR_STATE_CONFLICT);
            case OK -> {
            }
        }
    }

    private String randomToken(int bytes) {
        byte[] buffer = new byte[bytes];
        RANDOM.nextBytes(buffer);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }

    private String describeUserAgent(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return "未知浏览器";
        }
        UserAgent parsed = UserAgentUtil.parse(userAgent);
        if (parsed == null || parsed.getBrowser() == null
                || "Unknown".equalsIgnoreCase(parsed.getBrowser().getName())) {
            return "未知浏览器";
        }
        return parsed.getBrowser().getName();
    }

    private String maskIp(String ip) {
        if (!StringUtils.hasText(ip)) {
            return "";
        }
        String normalized = ip.trim().toLowerCase(java.util.Locale.ROOT);
        if ("127.0.0.1".equals(normalized)
                || "::1".equals(normalized)
                || "0:0:0:0:0:0:0:1".equals(normalized)
                || "::".equals(normalized)
                || "0.0.0.0".equals(normalized)
                || "0:0:0:0:0:0:0:0".equals(normalized)
                || "::ffff:127.0.0.1".equals(normalized)) {
            return "本机";
        }
        int lastDot = ip.lastIndexOf('.');
        if (lastDot > 0) {
            return ip.substring(0, lastDot + 1) + "*";
        }
        int lastColon = ip.lastIndexOf(':');
        if (lastColon > 0) {
            return ip.substring(0, lastColon + 1) + "*";
        }
        return "*";
    }
}
