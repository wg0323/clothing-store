package com.clothingstore.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "扫码请求")
public record QrScanDTO(
        @NotBlank @Size(max = 64) @Schema(description = "扫码设备描述，展示在网页端") String device) {
}
