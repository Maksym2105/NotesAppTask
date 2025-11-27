package org.com.notesapptask.notes.repository;

import java.util.Set;

import org.com.notesapptask.notes.model.Note;
import org.com.notesapptask.notes.model.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NoteRepository extends MongoRepository<Note, String> {

    Page<Note> findByTagsIn(Set<Tag> tags, Pageable pageable);
}

