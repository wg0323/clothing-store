package com.clothingstore.framework.security;

import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 业务代码取当前登录用户的唯一入口。
 */
@Component
public class CurrentUserProvider {

    public AuthUser require() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthUser user) {
            return user;
        }
        throw new BizException(ErrorCode.UNAUTHORIZED);
    }

    public Long requireUserId() {
        return require().id();
    }

    public AuthUser requireApp() {
        AuthUser user = require();
        if (user.clientType() != com.clothingstore.common.enums.ClientType.APP) {
            throw new BizException(ErrorCode.FORBIDDEN, "仅客户端可执行该操作");
        }
        return user;
    }
}
