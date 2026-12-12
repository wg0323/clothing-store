package com.clothingstore.auth.controller;

import com.clothingstore.common.response.Result;
import com.clothingstore.framework.security.CurrentUserProvider;
import com.clothingstore.user.service.UserService;
import com.clothingstore.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(userService.toVO(userService.requireById(currentUserProvider.requireUserId())));
    }
}
