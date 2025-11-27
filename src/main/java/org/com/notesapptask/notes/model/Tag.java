package org.com.notesapptask.notes.model;

import java.util.Arrays;

public enum Tag {
    BUSINESS,
    PERSONAL,
    IMPORTANT;

    public static Tag fromRaw(String value) {
        return Arrays.stream(values())
                .filter(tag -> tag.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported tag: " + value));
    }
}

