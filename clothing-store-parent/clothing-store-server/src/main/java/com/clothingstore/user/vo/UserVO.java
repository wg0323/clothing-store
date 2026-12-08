package com.clothingstore.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "当前用户信息")
public record UserVO(
        @Schema(description = "用户 ID，字符串输出") Long id,
        String username,
        String nickname,
        String avatarUrl) {
}
