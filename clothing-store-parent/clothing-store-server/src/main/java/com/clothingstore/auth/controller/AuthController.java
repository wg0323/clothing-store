package com.clothingstore.auth.controller;

import com.clothingstore.auth.dto.PasswordLoginDTO;
import com.clothingstore.auth.dto.RefreshDTO;
import com.clothingstore.auth.service.AuthService;
import com.clothingstore.auth.support.CookieSupport;
import com.clothingstore.auth.support.WebRequestUtils;
import com.clothingstore.auth.vo.TokenVO;
import com.clothingstore.common.exception.BizException;
import com.clothingstore.common.exception.ErrorCode;
import com.clothingstore.common.response.Result;
import com.clothingstore.framework.security.AuthCookies;
import com.clothingstore.framework.security.AuthProperties;
import com.clothingstore.framework.security.CurrentUserProvider;
import com.clothingstore.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CurrentUserProvider currentUserProvider;
    private final AuthProperties authProperties;

    @Operation(summary = "客户端账号密码登录")
    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody PasswordLoginDTO dto, HttpServletRequest request) {
        return Result.ok(authService.login(dto,
                WebRequestUtils.clientIp(request), WebRequestUtils.userAgent(request)));
    }

    @Operation(summary = "刷新令牌：Web 走 Cookie，App 走 body")
    @PostMapping("/refresh")
    public Result<?> refresh(@RequestBody(required = false) RefreshDTO dto,
                             @CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String cookieToken,
                             HttpServletResponse response) {
        String rawToken = cookieToken != null ? cookieToken : (dto == null ? null : dto.refreshToken());
        if (!StringUtils.hasText(rawToken)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        TokenVO token = authService.refresh(rawToken);
        if (cookieToken != null) {
            CookieSupport.write(response, token, authProperties);
            return Result.ok();
        }
        return Result.ok(token);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestBody(required = false) RefreshDTO dto,
                               @CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String cookieToken,
                               HttpServletResponse response) {
        authService.logout(cookieToken != null ? cookieToken : (dto == null ? null : dto.refreshToken()));
        CookieSupport.clear(response, authProperties);
        return Result.ok();
    }

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.me(currentUserProvider.requireUserId()));
    }
}
