package com.clothingstore.auth.support;

import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.framework.security.AuthCookies;
import com.clothingstore.framework.security.AuthProperties;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

/**
 * Web 端令牌只通过 HttpOnly Cookie 下发，JS 读不到。
 */
public final class CookieSupport {

    private CookieSupport() {
    }

    public static void write(HttpServletResponse response, TokenVO token, AuthProperties properties) {
        response.addHeader(HttpHeaders.SET_COOKIE, build(AuthCookies.ACCESS_TOKEN, token.accessToken(),
                "/", token.expiresIn(), properties.isCookieSecure()).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, build(AuthCookies.REFRESH_TOKEN, token.refreshToken(),
                AuthCookies.REFRESH_PATH, properties.getRefreshTtlSeconds(), properties.isCookieSecure()).toString());
    }

    public static void clear(HttpServletResponse response, AuthProperties properties) {
        response.addHeader(HttpHeaders.SET_COOKIE, build(AuthCookies.ACCESS_TOKEN, "",
                "/", 0, properties.isCookieSecure()).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, build(AuthCookies.REFRESH_TOKEN, "",
                AuthCookies.REFRESH_PATH, 0, properties.isCookieSecure()).toString());
    }

    private static ResponseCookie build(String name, String value, String path, long maxAgeSeconds, boolean secure) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .path(path)
                .maxAge(Duration.ofSeconds(maxAgeSeconds))
                .sameSite("Lax")
                .build();
    }
}
