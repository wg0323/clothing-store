package com.clothingstore.auth.spi;

import com.clothingstore.auth.support.AuthClients;
import com.clothingstore.user.entity.UserDO;
import com.clothingstore.user.service.UserService;
import com.example.auth.core.config.GrantType;
import com.example.auth.core.error.AuthException;
import com.example.auth.core.model.AuthPrincipal;
import com.example.auth.core.model.LoginCommand;
import com.example.auth.core.spi.PrincipalLoader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 账号密码登录的身份加载，仅服务 Android 端（clientId=app）。
 */
@Component
public class PasswordPrincipalLoader implements PrincipalLoader {

    private final UserService userService;

    private final PasswordEncoder passwordEncoder;

    private final String dummyHash;

    public PasswordPrincipalLoader(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("timing-equalizer");
    }

    @Override
    public AuthPrincipal load(LoginCommand command) {
        if (command.grantType() != GrantType.PASSWORD || !AuthClients.APP.equals(command.clientId())) {
            throw AuthException.unsupportedGrant();
        }
        String username = command.username() == null ? null : command.username().trim();
        UserDO user = StringUtils.hasText(username) ? userService.findByUsername(username) : null;
        String rawPassword = command.password() == null ? "" : command.password();
        boolean matched = passwordEncoder.matches(rawPassword, user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !matched || !Integer.valueOf(1).equals(user.getIsEnabled())
                || Integer.valueOf(1).equals(user.getIsDeleted())) {
            throw AuthException.loginFailed();
        }
        return AuthPrincipal.of(user.getId(), user.getNickname());
    }
}
