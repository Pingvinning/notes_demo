package com.example.githubapi.notes_demo;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    // CRUD
    public Note createNote(Note note) {
        // Валидация Title и Text уже есть в модели,здесь проверка на разрешенные теги.
        if (note.getTags() != null) {
            note.setTags(note.getTags().stream()
                    .filter(t -> Arrays.asList(Note.Tag.values()).contains(t))
                    .collect(Collectors.toList()));
        }
        return noteRepository.save(note);
    }

    public Note updateNote(String id, Note updatedNote) {
        return noteRepository.findById(id).map(note -> {
            note.setTitle(updatedNote.getTitle());
            note.setText(updatedNote.getText());
            note.setTags(updatedNote.getTags());
            return noteRepository.save(note);
        }).orElseThrow(() -> new NoSuchElementException("Note not found with id: " + id));
    }

    public void deleteNote(String id) {
        noteRepository.deleteById(id);
    }

    public Optional<Note> getNoteById(String id) {
        return noteRepository.findById(id);
    }

    // Фильтрация и Пагинация

    public Page<Note> getNotes(List<Note.Tag> tags, int page, int size) {
        // Сортировка
        Sort sort = Sort.by(Sort.Direction.DESC, "createdDate");
        Pageable pageable = PageRequest.of(page, size, sort);

        if (tags != null && !tags.isEmpty()) {
            // Фильтрация по тегам
            return noteRepository.findByTagsIn(tags, pageable);
        } else {
            // Получение всех заметок
            return noteRepository.findAll(pageable);
        }
    }

    // Расчет статистики слов

    public Map<String, Long> calculateWordStats(String noteId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NoSuchElementException("Note not found for stats: " + noteId));

        String text = note.getText();
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        // нижний регистр и очистка от знаков препинания
        String cleanText = text.toLowerCase()
                .replaceAll("[^a-zа-я0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (cleanText.isEmpty()) {
            return Collections.emptyMap();
        }

        // Разделение на слова и подсчет частоты
        Map<String, Long> wordCounts = Arrays.stream(cleanText.split(" "))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.groupingBy(
                        word -> word,
                        Collectors.counting()
                ));

        // Сорт по убыванию количества, потом по ключу
        return wordCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}
