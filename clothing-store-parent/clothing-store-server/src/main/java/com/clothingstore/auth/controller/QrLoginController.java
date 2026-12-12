package com.clothingstore.auth.controller;

import com.clothingstore.auth.model.QrExchangeResult;
import com.clothingstore.auth.service.QrLoginService;
import com.clothingstore.auth.support.AuthClients;
import com.clothingstore.auth.support.WebRequestUtils;
import com.clothingstore.auth.vo.QrExchangeVO;
import com.clothingstore.auth.vo.QrSessionCreatedVO;
import com.clothingstore.auth.vo.QrStatusVO;
import com.clothingstore.common.response.Result;
import com.example.auth.core.config.AuthProperties;
import com.example.auth.core.config.ClientProperties;
import com.example.auth.web.support.CookieWriter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
    private final AuthProperties authProperties;
    private final CookieWriter cookieWriter;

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

    @Operation(summary = "Web 兑换会话：refresh token 写 HttpOnly Cookie，access token 返回给页面")
    @PostMapping("/{ticket}/exchange")
    public Result<QrExchangeVO> exchange(@PathVariable String ticket,
                                         @RequestHeader(value = SECRET_HEADER, required = false) String secret,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        QrExchangeResult result = qrLoginService.exchange(ticket, secret,
                WebRequestUtils.clientIp(request), WebRequestUtils.userAgent(request));
        cookieWriter.write(response, AuthClients.WEB, webClient(), result.tokens().refreshToken());
        return Result.ok(new QrExchangeVO(result.user(), result.tokens().accessToken(),
                result.tokens().expiresIn()));
    }

    private ClientProperties webClient() {
        ClientProperties client = authProperties.getClients().get(AuthClients.WEB);
        if (client == null) {
            throw new IllegalStateException("app.auth.clients.web 未配置");
        }
        return client;
    }
}
