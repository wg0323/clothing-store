package com.clothingstore.framework.security;

/**
 * Cookie 名称与属性常量，Web 端与后端共用同一套约定。
 */
public final class AuthCookies {

    public static final String ACCESS_TOKEN = "cs_at";
    public static final String REFRESH_TOKEN = "cs_rt";
    public static final String REFRESH_PATH = "/api/auth";

    private AuthCookies() {
    }
}
