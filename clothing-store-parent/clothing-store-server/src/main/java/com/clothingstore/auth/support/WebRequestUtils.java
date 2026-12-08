package com.clothingstore.auth.support;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

/**
 * 统一取客户端 IP 与 UA；生产由 server.forward-headers-strategy 还原代理后的真实 IP。
 */
public final class WebRequestUtils {

    private WebRequestUtils() {
    }

    public static String clientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }

    public static String userAgent(HttpServletRequest request) {
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        return StringUtils.hasText(userAgent) ? userAgent : "";
    }
}
