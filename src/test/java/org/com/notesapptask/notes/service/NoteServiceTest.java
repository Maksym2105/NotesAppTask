package org.com.notesapptask.notes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.com.notesapptask.notes.dto.NoteRequest;
import org.com.notesapptask.notes.dto.NoteResponse;
import org.com.notesapptask.notes.dto.NoteStatsResponse;
import org.com.notesapptask.notes.dto.NoteSummaryResponse;
import org.com.notesapptask.notes.model.Note;
import org.com.notesapptask.notes.model.Tag;
import org.com.notesapptask.notes.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    private NoteService noteService;

    @BeforeEach
    void setUp() {
        noteService = new NoteService(noteRepository);
    }

    @Test
    void shouldCreateNoteWithValidatedFields() {
        NoteRequest request = new NoteRequest();
        request.setTitle("  First  ");
        request.setText("  text body  ");
        request.setTags(Set.of("business"));

        when(noteRepository.save(any(Note.class))).thenAnswer(invocation -> {
            Note note = invocation.getArgument(0);
            note.setId("id-1");
            note.setCreatedAt(Instant.parse("2024-01-01T00:00:00Z"));
            note.setUpdatedAt(Instant.parse("2024-01-01T00:00:00Z"));
            return note;
        });

        NoteResponse response = noteService.create(request);

        assertThat(response.getTitle()).isEqualTo("First");
        assertThat(response.getTags()).containsExactly("BUSINESS");

        ArgumentCaptor<Note> captor = ArgumentCaptor.forClass(Note.class);
        verify(noteRepository).save(captor.capture());
        assertThat(captor.getValue().getTags()).containsExactly(Tag.BUSINESS);
    }

    @Test
    void shouldRejectMissingTitle() {
        NoteRequest request = new NoteRequest();
        request.setText("text");

        assertThatThrownBy(() -> noteService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title is required");
    }

    @Test
    void shouldListNotesWithTags() {
        Page<Note> notePage = new PageImpl<>(java.util.List.of(new Note("Second", "body", Set.of(Tag.PERSONAL))),
                PageRequest.of(0, 10), 1);
        when(noteRepository.findByTagsIn(any(), any())).thenReturn(notePage);

        Page<NoteSummaryResponse> response = noteService.list(PageRequest.of(0, 10), Set.of("PERSONAL"));

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent()).hasSize(1);
    }

    @Test
    void shouldCalculateStats() {
        Note note = new Note("Stats", "note is just a note", Set.of(Tag.IMPORTANT));
        note.setId("stats-id");
        when(noteRepository.findById(anyString())).thenReturn(Optional.of(note));

        NoteStatsResponse stats = noteService.getStats("stats-id");

        assertThat(stats.getUniqueWordOccurrences()).containsExactlyEntriesOf(Map.of(
                "note", 2L,
                "a", 1L,
                "is", 1L,
                "just", 1L));
    }
}

