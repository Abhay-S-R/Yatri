package com.yatri.app;

import android.app.Application;
import android.os.Build;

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
    private String apiBaseUrl;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        session = new Session(new TokenStore(this));
        offline = new OfflineRepository(this);
        apiBaseUrl = resolveApiBaseUrl();
        api = new ApiClient(apiBaseUrl, session::token, session::onUnauthorized, 60_000);
    }

    private static String resolveApiBaseUrl() {
        String configured = BuildConfig.API_BASE_URL;
        // 10.0.2.2 only reaches the host from an emulator; on a physical debug device over USB
        // (`adb reverse tcp:8000 tcp:8000`), use loopback instead.
        if (BuildConfig.DEBUG && "http://10.0.2.2:8000".equals(configured) && !isEmulator()) {
            return "http://127.0.0.1:8000";
        }
        return configured;
    }

    private static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk".equals(Build.PRODUCT);
    }

    public static YatriApp get() {
        return instance;
    }

    public String apiBaseUrl() {
        return apiBaseUrl;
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
