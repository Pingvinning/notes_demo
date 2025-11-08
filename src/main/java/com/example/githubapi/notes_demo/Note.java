package com.example.githubapi.notes_demo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "notes")
public class Note {

    @Id
    private String id;

    @NotBlank(message = "Title must not be empty")
    private String title;

    private LocalDateTime createdDate = LocalDateTime.now();

    @NotBlank(message = "Text must not be empty")
    private String text;

    private List<Tag> tags;

    public enum Tag {
        BUSINESS,
        PERSONAL,
        IMPORTANT
    }
}
