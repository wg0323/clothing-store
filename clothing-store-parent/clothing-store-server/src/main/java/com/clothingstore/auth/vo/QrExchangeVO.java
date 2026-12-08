package com.clothingstore.auth.vo;

import com.clothingstore.user.vo.UserVO;

public record QrExchangeVO(UserVO user, TokenVO token) {
}
