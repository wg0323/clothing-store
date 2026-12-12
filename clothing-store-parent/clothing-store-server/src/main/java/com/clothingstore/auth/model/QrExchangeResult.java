package com.clothingstore.auth.model;

import com.clothingstore.user.vo.UserVO;
import com.example.auth.core.model.AuthTokens;

/**
 * 扫码兑换的服务层结果，refresh token 只允许 Controller 写 Cookie，不进响应体。
 */
public record QrExchangeResult(UserVO user, AuthTokens tokens) {
}
