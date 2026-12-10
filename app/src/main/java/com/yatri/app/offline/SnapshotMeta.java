package com.yatri.app.offline;

public class SnapshotMeta {
    public final String tripId;
    public final String destinationName;
    public final String startDate;
    public final String endDate;
    public final String downloadedAt;
    public final String generatedAt;

    public SnapshotMeta(String tripId, String destinationName, String startDate, String endDate,
                        String downloadedAt, String generatedAt) {
        this.tripId = tripId;
        this.destinationName = destinationName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.downloadedAt = downloadedAt;
        this.generatedAt = generatedAt;
    }
}
