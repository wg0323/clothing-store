package com.clothingstore.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "扫码后返回给手机的网页端信息")
public record QrScanVO(
        @Schema(description = "发起登录的浏览器") String webAgent,
        @Schema(description = "发起登录的 IP，末段已打码") String webIp,
        @Schema(description = "剩余有效期（秒）") long expiresIn) {
}
