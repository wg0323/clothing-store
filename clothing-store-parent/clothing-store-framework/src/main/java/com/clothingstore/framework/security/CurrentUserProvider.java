package com.clothingstore.framework.security;

import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.example.auth.core.model.AuthPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 业务代码取当前登录用户的唯一入口，认证主体由 auth-starter 写入 SecurityContext。
 */
@Component
public class CurrentUserProvider {

    public AuthPrincipal require() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthPrincipal principal) {
            return principal;
        }
        throw new BizException(ErrorCode.UNAUTHORIZED);
    }

    public Long requireUserId() {
        return require().userId();
    }
}
