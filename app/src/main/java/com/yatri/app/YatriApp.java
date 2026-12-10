package com.yatri.app;

import android.app.Application;

import com.yatri.app.api.ApiClient;
import com.yatri.app.auth.Session;
import com.yatri.app.auth.TokenStore;
import com.yatri.app.offline.OfflineRepository;

/** Holds app-wide singletons. Only the public API URL is configured here — no secrets. */
public class YatriApp extends Application {
    private static YatriApp instance;

    private Session session;
    private ApiClient api;
    private OfflineRepository offline;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        session = new Session(new TokenStore(this));
        offline = new OfflineRepository(this);
        api = new ApiClient(BuildConfig.API_BASE_URL, session::token, session::onUnauthorized, 60_000);
    }

    public static YatriApp get() {
        return instance;
    }

    public Session session() {
        return session;
    }

    public ApiClient api() {
        return api;
    }

    public OfflineRepository offline() {
        return offline;
    }
}
