package com.clothingstore.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "二维码会话创建结果")
public record QrSessionCreatedVO(
        @Schema(description = "二维码票据，写入二维码") String ticket,
        @Schema(description = "浏览器凭据，只返回给出码页面") String secret,
        @Schema(description = "二维码内容") String qrContent,
        @Schema(description = "有效期（秒）") long expiresIn,
        @Schema(description = "建议轮询间隔（毫秒）") long pollIntervalMs) {
}
