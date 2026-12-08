package com.clothingstore.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "二维码会话状态")
public record QrStatusVO(
        @Schema(description = "WAITING/SCANNED/CONFIRMED/CANCELED") String status,
        @Schema(description = "剩余有效期（秒）") long expiresIn,
        @Schema(description = "扫码设备，未扫描时为 null") String scannedDevice,
        @Schema(description = "确认后的用户昵称") String nickname) {
}
