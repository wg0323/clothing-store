package com.clothingstore.auth.service;

import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.common.enums.ClientType;

public interface TokenService {

    TokenVO issue(Long userId, String nickname, ClientType clientType);

    RefreshSubject consumeRefresh(String rawToken);

    void revoke(String rawToken);

    record RefreshSubject(Long userId, ClientType clientType) {
    }
}
