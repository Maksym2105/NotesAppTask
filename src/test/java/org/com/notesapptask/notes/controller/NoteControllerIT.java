package org.com.notesapptask.notes.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.com.notesapptask.notes.dto.NoteRequest;
import org.com.notesapptask.notes.dto.NoteResponse;
import org.com.notesapptask.notes.dto.NoteStatsResponse;
import org.com.notesapptask.notes.dto.NoteSummaryResponse;
import org.com.notesapptask.notes.exception.GlobalExceptionHandler;
import org.com.notesapptask.notes.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class NoteControllerIT {

    private MockMvc mockMvc;

    @Mock
    private NoteService noteService;

    @BeforeEach
    void setUp() {
        NoteController controller = new NoteController(noteService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateNote() throws Exception {
        NoteResponse response = new NoteResponse("id-1", "First note", "body", Set.of("BUSINESS"),
                Instant.now(), Instant.now());
        when(noteService.create(any(NoteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "First note",
                                  "text": "note is just a note",
                                  "tags": ["BUSINESS", "IMPORTANT"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("id-1"))
                .andExpect(jsonPath("$.title").value("First note"));

        verify(noteService).create(any(NoteRequest.class));
    }

    @Test
    void shouldListNotesWithPaginationAndFilter() throws Exception {
        NoteSummaryResponse summary = new NoteSummaryResponse("id-2", "Personal", Instant.now());
        Page<NoteSummaryResponse> page = new PageImpl<>(List.of(summary), PageRequest.of(0, 1), 1);
        when(noteService.list(any(Pageable.class), eq(Set.of("PERSONAL")))).thenReturn(page);

        mockMvc.perform(get("/api/notes?page=0&size=1&tags=PERSONAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Personal"));
    }

    @Test
    void shouldRejectInvalidPagination() throws Exception {
        mockMvc.perform(get("/api/notes?page=-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnStatsSorted() throws Exception {
        NoteStatsResponse stats = new NoteStatsResponse("id-3", Map.of("note", 2L, "is", 1L));
        when(noteService.getStats("id-3")).thenReturn(stats);

        mockMvc.perform(get("/api/notes/id-3/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uniqueWordOccurrences.note").value(2))
                .andExpect(jsonPath("$.uniqueWordOccurrences.is").value(1));
    }

    @Test
    void shouldUpdateAndDeleteNote() throws Exception {
        NoteResponse updated = new NoteResponse("id-4", "Updated", "text", Set.of("IMPORTANT"),
                Instant.now(), Instant.now());
        when(noteService.update(eq("id-4"), any(NoteRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/notes/id-4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated",
                                  "text": "updated text",
                                  "tags": ["IMPORTANT"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        mockMvc.perform(delete("/api/notes/id-4"))
                .andExpect(status().isNoContent());

        verify(noteService).delete("id-4");
    }
}

