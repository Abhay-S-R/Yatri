package com.yatri.app.offline;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.yatri.app.model.OfflinePack;

import org.json.JSONException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Download / read / delete trip snapshots. All methods block: call them via ui.Async.
 * Saving replaces a trip's snapshot inside one transaction, so a failed download keeps
 * the previous copy intact.
 */
public class OfflineRepository {

    public static class Snapshot {
        public final OfflinePack pack;
        public final String downloadedAt;

        Snapshot(OfflinePack pack, String downloadedAt) {
            this.pack = pack;
            this.downloadedAt = downloadedAt;
        }
    }

    private final OfflineDbHelper helper;

    public OfflineRepository(Context context) {
        helper = new OfflineDbHelper(context.getApplicationContext());
    }

    public SnapshotMeta save(String packJson) throws OfflinePackValidator.InvalidPackException {
        OfflinePack pack = OfflinePackValidator.validate(packJson);
        PackSplitter.Parts parts;
        try {
            parts = PackSplitter.split(packJson);
        } catch (JSONException e) {
            throw new OfflinePackValidator.InvalidPackException(e.getMessage());
        }
        String downloadedAt = Instant.now().toString();
        String tripId = pack.trip.id;
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            deleteRows(db, tripId);
            ContentValues t = new ContentValues();
            t.put("trip_id", tripId);
            t.put("pack_version", pack.packVersion);
            t.put("generated_at", pack.generatedAt);
            t.put("downloaded_at", downloadedAt);
            t.put("destination_name", pack.destName);
            t.put("start_date", pack.trip.startDate);
            t.put("end_date", pack.trip.endDate);
            t.put("base_json", parts.baseJson);
            db.insertOrThrow("offline_trips", null, t);
            for (int i = 0; i < parts.dayJson.size(); i++) {
                ContentValues d = new ContentValues();
                d.put("trip_id", tripId);
                d.put("day_no", parts.dayNos.get(i));
                d.put("day_json", parts.dayJson.get(i));
                db.insertOrThrow("offline_days", null, d);
            }
            for (int i = 0; i < parts.itemJson.size(); i++) {
                ContentValues c = new ContentValues();
                c.put("trip_id", tripId);
                c.put("item_id", parts.itemIds.get(i));
                c.put("position", i);
                c.put("item_json", parts.itemJson.get(i));
                db.insertOrThrow("offline_checklist", null, c);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return new SnapshotMeta(tripId, pack.destName, pack.trip.startDate, pack.trip.endDate,
                downloadedAt, pack.generatedAt);
    }

    /** Returns null when the trip was never downloaded or the stored copy is corrupt. */
    public Snapshot get(String tripId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String base;
        String downloadedAt;
        try (Cursor c = db.rawQuery(
                "SELECT base_json, downloaded_at FROM offline_trips WHERE trip_id = ?",
                new String[]{tripId})) {
            if (!c.moveToFirst()) return null;
            base = c.getString(0);
            downloadedAt = c.getString(1);
        }
        List<String> days = column(db,
                "SELECT day_json FROM offline_days WHERE trip_id = ? ORDER BY day_no", tripId);
        List<String> items = column(db,
                "SELECT item_json FROM offline_checklist WHERE trip_id = ? ORDER BY position", tripId);
        try {
            String json = PackSplitter.join(base, days, items);
            return new Snapshot(OfflinePackValidator.validate(json), downloadedAt);
        } catch (JSONException | OfflinePackValidator.InvalidPackException e) {
            // A partial or corrupt copy must not be shown as a downloaded trip.
            return null;
        }
    }

    public List<SnapshotMeta> list() {
        List<SnapshotMeta> out = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT trip_id, destination_name, start_date, end_date, "
                + "downloaded_at, generated_at FROM offline_trips ORDER BY start_date", null)) {
            while (c.moveToNext()) {
                out.add(new SnapshotMeta(c.getString(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5)));
            }
        }
        return out;
    }

    public SnapshotMeta meta(String tripId) {
        for (SnapshotMeta m : list()) if (m.tripId.equals(tripId)) return m;
        return null;
    }

    public void delete(String tripId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            deleteRows(db, tripId);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Logout policy: downloaded trips belong to the signed-in user, so remove them all. */
    public void clearAll() {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("offline_checklist", null, null);
            db.delete("offline_days", null, null);
            db.delete("offline_trips", null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static void deleteRows(SQLiteDatabase db, String tripId) {
        String[] args = {tripId};
        db.delete("offline_checklist", "trip_id = ?", args);
        db.delete("offline_days", "trip_id = ?", args);
        db.delete("offline_trips", "trip_id = ?", args);
    }

    private static List<String> column(SQLiteDatabase db, String sql, String arg) {
        List<String> out = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, new String[]{arg})) {
            while (c.moveToNext()) out.add(c.getString(0));
        }
        return out;
    }
}
