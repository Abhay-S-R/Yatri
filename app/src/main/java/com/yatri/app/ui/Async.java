package com.yatri.app.ui;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Runs blocking work (network, SQLite) off the main thread and delivers results on it. */
public final class Async {
    private Async() {}

    public interface Task<T> {
        T run() throws Exception;
    }

    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception e);
    }

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static <T> void run(Task<T> task, Callback<T> callback) {
        POOL.execute(() -> {
            try {
                T value = task.run();
                MAIN.post(() -> callback.onSuccess(value));
            } catch (Exception e) {
                MAIN.post(() -> callback.onError(e));
            }
        });
    }
}
