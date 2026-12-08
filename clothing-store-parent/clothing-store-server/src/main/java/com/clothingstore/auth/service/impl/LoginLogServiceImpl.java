package com.clothingstore.auth.service.impl;

import com.clothingstore.auth.entity.LoginLogDO;
import com.clothingstore.auth.enums.LoginType;
import com.clothingstore.auth.mapper.LoginLogMapper;
import com.clothingstore.auth.service.LoginLogService;
import com.clothingstore.common.enums.ClientType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginLogServiceImpl implements LoginLogService {

    private static final int MAX_USER_AGENT_LENGTH = 255;

    private final LoginLogMapper loginLogMapper;

    @Override
    public void record(Long userId, ClientType clientType, LoginType loginType, boolean success,
                       String failReason, String ip, String userAgent) {
        try {
            LoginLogDO log = new LoginLogDO();
            log.setUserId(userId);
            log.setClientType(clientType.name());
            log.setLoginType(loginType.name());
            log.setIsSuccess(success ? 1 : 0);
            log.setFailReason(failReason);
            log.setIp(StringUtils.hasText(ip) ? ip : "");
            log.setUserAgent(truncate(userAgent));
            loginLogMapper.insert(log);
        } catch (RuntimeException exception) {
            log.warn("login log write failed, userId={}", userId, exception);
        }
    }

    private String truncate(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.length() <= MAX_USER_AGENT_LENGTH ? value : value.substring(0, MAX_USER_AGENT_LENGTH);
    }
}
