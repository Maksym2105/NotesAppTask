package org.com.notesapptask.notes.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import org.com.notesapptask.notes.dto.NoteResponse;
import org.com.notesapptask.notes.dto.NoteSummaryResponse;
import org.com.notesapptask.notes.model.Note;

public final class NoteMapper {

    private NoteMapper() {
    }

    public static NoteResponse toResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getText(),
                mapTags(note),
                note.getCreatedAt(),
                note.getUpdatedAt());
    }

    public static NoteSummaryResponse toSummary(Note note) {
        return new NoteSummaryResponse(note.getId(), note.getTitle(), note.getCreatedAt());
    }

    private static Set<String> mapTags(Note note) {
        return note.getTags().stream()
                .map(Enum::name)
                .collect(Collectors.toUnmodifiableSet());
    }
}

