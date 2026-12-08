package com.clothingstore.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "令牌对")
public record TokenVO(
        @Schema(description = "访问令牌，Web 端不返回，仅写入 Cookie") String accessToken,
        @Schema(description = "刷新令牌，Web 端不返回，仅写入 Cookie") String refreshToken,
        @Schema(description = "访问令牌有效期（秒）") long expiresIn) {
}
