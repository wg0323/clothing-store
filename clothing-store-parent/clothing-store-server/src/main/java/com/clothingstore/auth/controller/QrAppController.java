package com.clothingstore.auth.controller;

import com.clothingstore.auth.dto.QrScanDTO;
import com.clothingstore.auth.service.QrLoginService;
import com.clothingstore.auth.support.WebRequestUtils;
import com.clothingstore.auth.vo.QrScanVO;
import com.clothingstore.common.response.Result;
import com.clothingstore.framework.security.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * App 端扫码接口。/api/app/** 由 auth-starter 绑定 ROLE_CLIENT_APP，Web 端令牌无法调用。
 */
@Tag(name = "扫码登录")
@RestController
@RequestMapping("/api/app/qr")
@RequiredArgsConstructor
public class QrAppController {

    private final QrLoginService qrLoginService;
    private final CurrentUserProvider currentUserProvider;

    @Operation(summary = "App 扫码登记")
    @PostMapping("/{ticket}/scan")
    public Result<QrScanVO> scan(@PathVariable String ticket,
                                 @Valid @RequestBody QrScanDTO dto,
                                 HttpServletRequest request) {
        return Result.ok(qrLoginService.scan(ticket, currentUserProvider.requireUserId(),
                dto.device(), WebRequestUtils.clientIp(request)));
    }

    @Operation(summary = "App 确认登录")
    @PostMapping("/{ticket}/confirm")
    public Result<Void> confirm(@PathVariable String ticket) {
        qrLoginService.confirm(ticket, currentUserProvider.requireUserId());
        return Result.ok();
    }

    @Operation(summary = "App 取消登录")
    @PostMapping("/{ticket}/cancel")
    public Result<Void> cancel(@PathVariable String ticket) {
        qrLoginService.cancel(ticket, currentUserProvider.requireUserId());
        return Result.ok();
    }
}
