package com.clothingstore.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "刷新请求，App 在 body 传，Web 走 Cookie")
public record RefreshDTO(@Schema(description = "刷新令牌") String refreshToken) {
}
