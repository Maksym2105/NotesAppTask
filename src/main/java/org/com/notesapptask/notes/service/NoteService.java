package org.com.notesapptask.notes.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.com.notesapptask.notes.dto.NoteRequest;
import org.com.notesapptask.notes.dto.NoteResponse;
import org.com.notesapptask.notes.dto.NoteStatsResponse;
import org.com.notesapptask.notes.dto.NoteSummaryResponse;
import org.com.notesapptask.notes.exception.NoteNotFoundException;
import org.com.notesapptask.notes.mapper.NoteMapper;
import org.com.notesapptask.notes.model.Note;
import org.com.notesapptask.notes.model.Tag;
import org.com.notesapptask.notes.repository.NoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public NoteResponse create(NoteRequest request) {
        validate(request);
        Note note = new Note(request.getTitle().trim(), request.getText().trim(), parseTags(request.getTags()));
        return NoteMapper.toResponse(noteRepository.save(note));
    }

    public Page<NoteSummaryResponse> list(Pageable pageable, Set<String> tags) {
        Page<Note> notePage;

        if (tags == null || tags.isEmpty()) {
            notePage = noteRepository.findAll(pageable);
        } else {
            notePage = noteRepository.findByTagsIn(parseTags(tags), pageable);
        }

        return new PageImpl<>(
                notePage.getContent().stream().map(NoteMapper::toSummary).toList(),
                pageable,
                notePage.getTotalElements());
    }

    public NoteResponse getById(String id) {
        return NoteMapper.toResponse(getNoteOrThrow(id));
    }

    public NoteResponse update(String id, NoteRequest request) {
        Note note = getNoteOrThrow(id);
        validate(request);
        note.setTitle(request.getTitle().trim());
        note.setText(request.getText().trim());
        note.setTags(parseTags(request.getTags()));
        return NoteMapper.toResponse(noteRepository.save(note));
    }

    public void delete(String id) {
        Note note = getNoteOrThrow(id);
        noteRepository.delete(note);
    }

    public NoteStatsResponse getStats(String id) {
        Note note = getNoteOrThrow(id);
        Map<String, Long> stats = calculateStats(note.getText());
        return new NoteStatsResponse(note.getId(), stats);
    }

    private Note getNoteOrThrow(String id) {
        return noteRepository.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
    }

    private Set<Tag> parseTags(Set<String> tags) {
        if (tags == null) {
            return Set.of();
        }

        return tags.stream()
                .filter(tag -> tag != null && !tag.isBlank())
                .map(String::trim)
                .map(Tag::fromRaw)
                .collect(Collectors.toUnmodifiableSet());
    }

    private Map<String, Long> calculateStats(String text) {
        if (text == null || text.isBlank()) {
            return Map.of();
        }

        Map<String, Long> counts = wordsStream(text)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    private Stream<String> wordsStream(String text) {
        return Stream.of(text.toLowerCase().split("[^a-z0-9']+"))
                .map(String::trim)
                .filter(word -> !word.isBlank());
    }

    private void validate(NoteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        if (request.getText() == null || request.getText().isBlank()) {
            throw new IllegalArgumentException("Text is required");
        }
    }
}

