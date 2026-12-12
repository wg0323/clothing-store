package com.clothingstore.auth.spi;

import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.mapper.UserMapper;
import com.example.auth.core.model.AuthState;
import com.example.auth.core.spi.AuthStateProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 账号状态回查。app 与 web 共用 sys_user 一个账号域，clientId 不参与判定。
 */
@Component
@RequiredArgsConstructor
public class AccountStateProvider implements AuthStateProvider {

    private final UserMapper userMapper;

    @Override
    public AuthState load(String clientId, Long userId) {
        UserDO user = userMapper.selectById(userId);
        if (user == null || Integer.valueOf(1).equals(user.getIsDeleted())
                || !Integer.valueOf(1).equals(user.getIsEnabled())) {
            return AuthState.disabledState();
        }
        return new AuthState(true, false);
    }
}
