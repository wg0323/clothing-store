package com.clothingstore.auth.service;

import com.clothingstore.auth.dto.PasswordLoginDTO;
import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.user.vo.UserVO;

public interface AuthService {

    TokenVO login(PasswordLoginDTO dto, String ip, String userAgent);

    TokenVO refresh(String rawRefreshToken);

    void logout(String rawRefreshToken);

    UserVO me(Long userId);
}
