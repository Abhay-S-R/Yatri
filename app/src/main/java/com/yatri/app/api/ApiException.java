package com.yatri.app.api;

/** API failure with the backend's error code ({"error": {"code", "message"}}). */
public class ApiException extends Exception {
    public final int status;
    public final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public boolean isNetwork() {
        return "network_error".equals(code) || "timeout".equals(code);
    }

    public boolean isAuth() {
        return status == 401;
    }

    public boolean isSessionExpired() {
        return "token_expired".equals(code) || "invalid_token".equals(code);
    }
}
