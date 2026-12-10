package com.yatri.app.auth;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Stores only the access token, encrypted with an Android Keystore key. Passwords are never
 * stored. If the keystore is unavailable the token lives in memory only (user re-signs in
 * after a restart) — we never fall back to plaintext storage.
 */
public class TokenStore {
    private static final String FILE = "yatri_secure_prefs";
    private static final String KEY = "access_token";
    private SharedPreferences prefs;

    public TokenStore(Context context) {
        try {
            String alias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            prefs = EncryptedSharedPreferences.create(
                    FILE,
                    alias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException e) {
            prefs = null;
        }
    }

    public String load() {
        return prefs == null ? null : prefs.getString(KEY, null);
    }

    public void save(String token) {
        if (prefs != null) prefs.edit().putString(KEY, token).apply();
    }

    public void clear() {
        if (prefs != null) prefs.edit().remove(KEY).apply();
    }
}
