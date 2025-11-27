package org.com.notesapptask.notes.dto;

import java.time.Instant;
public class NoteSummaryResponse {
    private final String id;
    private final String title;
    private final Instant createdAt;

    public NoteSummaryResponse(String id, String title, Instant createdAt) {
        this.id = id;
        this.title = title;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}

