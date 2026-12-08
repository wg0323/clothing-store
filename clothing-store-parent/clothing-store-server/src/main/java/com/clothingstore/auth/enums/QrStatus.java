package com.clothingstore.auth.enums;

/**
 * 二维码会话状态，过期与已消费都不落字段，由键不存在表达。
 */
public enum QrStatus {
    WAITING,
    SCANNED,
    CONFIRMED,
    CANCELED
}
