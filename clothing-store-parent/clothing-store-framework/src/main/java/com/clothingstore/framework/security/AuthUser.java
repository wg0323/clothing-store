package com.clothingstore.framework.security;

import com.clothingstore.common.enums.ClientType;

/**
 * 认证通过后放入 SecurityContext 的当前用户。
 */
public record AuthUser(Long id, String nickname, ClientType clientType) {
}
