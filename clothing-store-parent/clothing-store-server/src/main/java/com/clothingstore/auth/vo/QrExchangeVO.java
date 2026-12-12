package com.clothingstore.auth.vo;

import com.clothingstore.user.vo.UserVO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "扫码兑换结果，refresh token 只写 HttpOnly Cookie")
public record QrExchangeVO(
        @Schema(description = "登录用户") UserVO user,
        @Schema(description = "access token") String accessToken,
        @Schema(description = "access token 有效期（秒）") int expiresIn) {
}
