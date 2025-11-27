package org.com.notesapptask.notes.exception;

public class NoteNotFoundException extends RuntimeException {

    public NoteNotFoundException(String id) {
        super("Note not found: " + id);
    }
}

