package com.clothingstore.auth.controller;

import com.clothingstore.auth.dto.QrScanDTO;
import com.clothingstore.auth.service.QrLoginService;
import com.clothingstore.auth.support.CookieSupport;
import com.clothingstore.auth.support.WebRequestUtils;
import com.clothingstore.auth.vo.QrExchangeVO;
import com.clothingstore.auth.vo.QrScanVO;
import com.clothingstore.auth.vo.QrSessionCreatedVO;
import com.clothingstore.auth.vo.QrStatusVO;
import com.clothingstore.common.response.Result;
import com.clothingstore.framework.security.AuthProperties;
import com.clothingstore.framework.security.CurrentUserProvider;
import com.clothingstore.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "扫码登录")
@RestController
@RequestMapping("/api/auth/qr/sessions")
@RequiredArgsConstructor
public class QrLoginController {

    private static final String SECRET_HEADER = "X-QR-Secret";

    private final QrLoginService qrLoginService;
    private final CurrentUserProvider currentUserProvider;
    private final AuthProperties authProperties;

    @Operation(summary = "创建二维码会话，仅返回给 Web 出码页面")
    @PostMapping
    public Result<QrSessionCreatedVO> create(HttpServletRequest request) {
        return Result.ok(qrLoginService.create(
                WebRequestUtils.clientIp(request), WebRequestUtils.userAgent(request)));
    }

    @Operation(summary = "Web 查询会话状态")
    @GetMapping("/{ticket}")
    public Result<QrStatusVO> status(@PathVariable String ticket,
                                     @RequestHeader(value = SECRET_HEADER, required = false) String secret) {
        return Result.ok(qrLoginService.status(ticket, secret));
    }

    @Operation(summary = "App 扫码登记")
    @PostMapping("/{ticket}/scan")
    public Result<QrScanVO> scan(@PathVariable String ticket,
                                 @Valid @RequestBody QrScanDTO dto,
                                 HttpServletRequest request) {
        return Result.ok(qrLoginService.scan(ticket, currentUserProvider.requireApp().id(),
                dto.device(), WebRequestUtils.clientIp(request)));
    }

    @Operation(summary = "App 确认登录")
    @PostMapping("/{ticket}/confirm")
    public Result<Void> confirm(@PathVariable String ticket) {
        qrLoginService.confirm(ticket, currentUserProvider.requireApp().id());
        return Result.ok();
    }

    @Operation(summary = "App 取消登录")
    @PostMapping("/{ticket}/cancel")
    public Result<Void> cancel(@PathVariable String ticket) {
        qrLoginService.cancel(ticket, currentUserProvider.requireApp().id());
        return Result.ok();
    }

    @Operation(summary = "Web 兑换会话，成功后写 HttpOnly Cookie")
    @PostMapping("/{ticket}/exchange")
    public Result<UserVO> exchange(@PathVariable String ticket,
                                   @RequestHeader(value = SECRET_HEADER, required = false) String secret,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        QrExchangeVO result = qrLoginService.exchange(ticket, secret,
                WebRequestUtils.clientIp(request), WebRequestUtils.userAgent(request));
        CookieSupport.write(response, result.token(), authProperties);
        return Result.ok(result.user());
    }
}
