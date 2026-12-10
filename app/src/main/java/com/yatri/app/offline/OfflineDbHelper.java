package com.yatri.app.offline;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Local SQLite store for read-only trip snapshots. Never a second source of truth. */
public class OfflineDbHelper extends SQLiteOpenHelper {
    private static final String NAME = "yatri_offline.db";
    private static final int VERSION = 1;

    public OfflineDbHelper(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE offline_trips ("
                + "trip_id TEXT PRIMARY KEY NOT NULL,"
                + "pack_version INTEGER NOT NULL,"
                + "generated_at TEXT NOT NULL,"
                + "downloaded_at TEXT NOT NULL,"
                + "destination_name TEXT NOT NULL,"
                + "start_date TEXT NOT NULL,"
                + "end_date TEXT NOT NULL,"
                + "base_json TEXT NOT NULL)");
        db.execSQL("CREATE TABLE offline_days ("
                + "trip_id TEXT NOT NULL,"
                + "day_no INTEGER NOT NULL,"
                + "day_json TEXT NOT NULL,"
                + "PRIMARY KEY (trip_id, day_no))");
        db.execSQL("CREATE TABLE offline_checklist ("
                + "trip_id TEXT NOT NULL,"
                + "item_id TEXT NOT NULL,"
                + "position INTEGER NOT NULL,"
                + "item_json TEXT NOT NULL,"
                + "PRIMARY KEY (trip_id, item_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Snapshots are disposable copies; rebuild on schema change.
        db.execSQL("DROP TABLE IF EXISTS offline_checklist");
        db.execSQL("DROP TABLE IF EXISTS offline_days");
        db.execSQL("DROP TABLE IF EXISTS offline_trips");
        onCreate(db);
    }
}
