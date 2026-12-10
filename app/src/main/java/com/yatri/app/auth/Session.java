package com.yatri.app.auth;

import com.yatri.app.api.ApiException;

/** Current sign-in state. The token is the only identity the app holds. */
public class Session {
    private final TokenStore store;
    private volatile String token;
    private volatile boolean expired;

    public Session(TokenStore store) {
        this.store = store;
        this.token = store.load();
    }

    public String token() {
        return token;
    }

    public boolean isSignedIn() {
        return token != null;
    }

    public void signedIn(String newToken) {
        store.save(newToken);
        token = newToken;
        expired = false;
    }

    /** Called by ApiClient on any 401 for an authenticated call. */
    public void onUnauthorized(ApiException e) {
        if (token != null) {
            if (e.isSessionExpired()) expired = true;
            clear();
        }
    }

    /** True once after the session expired, so the login screen can explain why. */
    public boolean consumeExpired() {
        boolean e = expired;
        expired = false;
        return e;
    }

    public void clear() {
        token = null;
        store.clear();
    }
}
