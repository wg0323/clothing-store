package com.clothingstore.auth.service;

import com.clothingstore.auth.enums.LoginType;
import com.clothingstore.common.enums.ClientType;

public interface LoginLogService {

    void record(Long userId, ClientType clientType, LoginType loginType, boolean success,
                String failReason, String ip, String userAgent);
}
