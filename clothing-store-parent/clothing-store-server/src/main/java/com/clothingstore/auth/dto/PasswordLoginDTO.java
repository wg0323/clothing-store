package com.clothingstore.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "账号密码登录")
public record PasswordLoginDTO(
        @NotBlank @Size(max = 32) @Schema(description = "用户名") String username,
        @NotBlank @Size(max = 64) @Schema(description = "密码") String password) {
}
