package com.example.demo.Controller;

import com.example.demo.Entity.Note;
import com.example.demo.Service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    public record Input(@NotBlank @Size(max = 255) String subject,
                        @NotBlank @Size(max = 255) String title,
                        @NotBlank @Size(max = 255) String fileName) {}

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Note create(@Valid @RequestBody Input input) {
        Note item = new Note();
        item.setSubject(input.subject().strip());
        item.setTitle(input.title().strip());
        item.setFileName(input.fileName().strip());
        return service.saveNote(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteNote(id);
    }
}
