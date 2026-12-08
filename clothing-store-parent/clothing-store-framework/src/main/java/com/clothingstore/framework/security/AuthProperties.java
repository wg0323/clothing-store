package com.clothingstore.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 认证相关配置，密钥与 Cookie 属性由环境变量覆盖。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    /** JWT 签名密钥，至少 32 字节 */
    private String jwtSecret;

    /** access token 有效期（秒） */
    private long accessTtlSeconds = 900;

    /** refresh token 有效期（秒） */
    private long refreshTtlSeconds = 604800;

    /** Cookie 是否只在 HTTPS 下发送，生产必须为 true */
    private boolean cookieSecure = false;

    /** 二维码内容里的 Web 站点地址 */
    private String webBaseUrl = "http://localhost:5173";

    /** 二维码会话有效期（秒） */
    private long qrTtlSeconds = 180;

    /** 确认后留给浏览器兑换的时间（秒） */
    private long qrConfirmTtlSeconds = 60;

    /** 前端轮询间隔（毫秒） */
    private long qrPollIntervalMs = 1200;
}
