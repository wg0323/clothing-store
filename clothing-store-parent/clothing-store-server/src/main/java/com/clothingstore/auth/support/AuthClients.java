package com.clothingstore.auth.support;

/**
 * auth-starter 的端标识，必须与 application.yml 的 app.auth.clients 键一致。
 */
public final class AuthClients {

    public static final String APP = "app";

    public static final String WEB = "web";

    private AuthClients() {
    }
}
