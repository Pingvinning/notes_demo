package com.example.githubapi.notes_demo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface NoteRepository extends MongoRepository<Note, String> {

    // Используется для фильтрации по одному или нескольким тегам с пагинацией
    Page<Note> findByTagsIn(List<Note.Tag> tags, Pageable pageable);
}
