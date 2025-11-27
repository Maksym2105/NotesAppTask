package org.com.notesapptask.notes.dto;

import java.time.Instant;
import java.util.Set;

public class NoteResponse {

    private String id;
    private String title;
    private String text;
    private Set<String> tags;
    private Instant createdAt;
    private Instant updatedAt;

    public NoteResponse(String id, String title, String text, Set<String> tags, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tags = tags;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

