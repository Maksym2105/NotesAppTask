package org.com.notesapptask.notes.dto;

import java.util.LinkedHashSet;
import java.util.Set;

public class NoteRequest {

    private String title;

    private String text;

    private Set<String> tags = new LinkedHashSet<>();

    public NoteRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(tags);
    }
}

