package com.clothingstore.auth.service.impl;

import com.clothingstore.auth.dto.PasswordLoginDTO;
import com.clothingstore.auth.enums.LoginType;
import com.clothingstore.auth.service.AuthService;
import com.clothingstore.auth.service.LoginLogService;
import com.clothingstore.auth.service.TokenService;
import com.clothingstore.auth.store.RateLimitStore;
import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.common.enums.ClientType;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.service.UserService;
import com.clothingstore.user.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String LOGIN_LIMIT_PREFIX = "cs:auth:ratelimit:login:";
    private static final int LOGIN_FAILURE_LIMIT = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(15);
    private static final String LOGIN_FAILED_MESSAGE = "用户名或密码错误";

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RateLimitStore rateLimitStore;
    private final LoginLogService loginLogService;
    private final String dummyHash;

    public AuthServiceImpl(UserService userService, PasswordEncoder passwordEncoder, TokenService tokenService,
                           RateLimitStore rateLimitStore, LoginLogService loginLogService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.rateLimitStore = rateLimitStore;
        this.loginLogService = loginLogService;
        this.dummyHash = passwordEncoder.encode("timing-equalizer");
    }

    @Override
    public TokenVO login(PasswordLoginDTO dto, String ip, String userAgent) {
        String username = dto.username().trim();
        String limitKey = LOGIN_LIMIT_PREFIX + username;
        if (rateLimitStore.get(limitKey) >= LOGIN_FAILURE_LIMIT) {
            throw new BizException(ErrorCode.TOO_MANY_REQUESTS, "登录失败次数过多，请 15 分钟后再试");
        }

        UserDO user = userService.findByUsername(username);
        boolean matched = passwordEncoder.matches(dto.password(),
                user == null ? dummyHash : user.getPasswordHash());
        boolean enabled = user != null && Integer.valueOf(1).equals(user.getIsEnabled());

        if (user == null || !matched || !enabled) {
            rateLimitStore.increment(limitKey, LOGIN_WINDOW);
            loginLogService.record(user == null ? null : user.getId(), ClientType.APP, LoginType.PASSWORD,
                    false, LOGIN_FAILED_MESSAGE, ip, userAgent);
            throw new BizException(ErrorCode.UNAUTHORIZED, LOGIN_FAILED_MESSAGE);
        }

        rateLimitStore.reset(limitKey);
        loginLogService.record(user.getId(), ClientType.APP, LoginType.PASSWORD, true, null, ip, userAgent);
        return tokenService.issue(user.getId(), user.getNickname(), ClientType.APP);
    }

    @Override
    public TokenVO refresh(String rawRefreshToken) {
        TokenService.RefreshSubject subject = tokenService.consumeRefresh(rawRefreshToken);
        UserDO user = userService.requireById(subject.userId());
        return tokenService.issue(user.getId(), user.getNickname(), subject.clientType());
    }

    @Override
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            tokenService.revoke(rawRefreshToken);
        }
    }

    @Override
    public UserVO me(Long userId) {
        return userService.toVO(userService.requireById(userId));
    }
}
