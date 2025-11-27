package org.com.notesapptask.notes.dto;

import java.util.Map;

public class NoteStatsResponse {

    private final String noteId;
    private final Map<String, Long> uniqueWordOccurrences;

    public NoteStatsResponse(String noteId, Map<String, Long> uniqueWordOccurrences) {
        this.noteId = noteId;
        this.uniqueWordOccurrences = uniqueWordOccurrences;
    }

    public String getNoteId() {
        return noteId;
    }

    public Map<String, Long> getUniqueWordOccurrences() {
        return uniqueWordOccurrences;
    }
}

