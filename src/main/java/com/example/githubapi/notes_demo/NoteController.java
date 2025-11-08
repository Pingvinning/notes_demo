package com.example.githubapi.notes_demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private NoteService noteService;

    // DTO для отображения списка
    private record NoteView(String id, String title, java.time.LocalDateTime createdDate) {}

    // Созд заметки
    @PostMapping
    public ResponseEntity<Note> createNote(@Valid @RequestBody Note note) {
        Note createdNote = noteService.createNote(note);
        return new ResponseEntity<>(createdNote, HttpStatus.CREATED);
    }

    // Получение списка с фильтрацией, сортировкой и пагинацией
    @GetMapping
    public ResponseEntity<Page<NoteView>> getNotes(
            @RequestParam(required = false) List<Note.Tag> tags,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Note> notesPage = noteService.getNotes(tags, page, size);

        // Преобразование в NoteView
        Page<NoteView> viewPage = notesPage.map(note -> new NoteView(note.getId(), note.getTitle(), note.getCreatedDate()));

        return ResponseEntity.ok(viewPage);
    }

    // Получение отдельной заметки
    @GetMapping("/{id}")
    public ResponseEntity<Note> getNote(@PathVariable String id) {
        return noteService.getNoteById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Получение статистики
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Long>> getWordStats(@PathVariable String id) {
        try {
            Map<String, Long> stats = noteService.calculateWordStats(id);
            return ResponseEntity.ok(stats);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Обновление
    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable String id, @Valid @RequestBody Note note) {
        try {
            Note updatedNote = noteService.updateNote(id, note);
            return ResponseEntity.ok(updatedNote);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Удаление
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

    // Обработка ошибок валидации
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        fieldError -> fieldError.getField(),
                        fieldError -> fieldError.getDefaultMessage()
                ));
    }
}
