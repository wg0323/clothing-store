package com.clothingstore.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 扫码登录自身参数；认证与令牌参数统一由 auth-starter 的 app.auth 管理。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.qr")
public class QrProperties {

    /** 二维码内容里的 Web 站点地址 */
    private String webBaseUrl = "http://localhost:5173";

    /** 二维码会话有效期（秒） */
    private int ttlSeconds = 180;

    /** 确认后留给浏览器兑换的时间（秒） */
    private int confirmTtlSeconds = 60;

    /** 前端轮询间隔（毫秒） */
    private int pollIntervalMs = 1200;
}
