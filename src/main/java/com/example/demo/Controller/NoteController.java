package com.example.demo.Controller;

import com.example.demo.Entity.Note;
import com.example.demo.Service.NoteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    public record Input(@NotBlank @Size(max = 255) String subject,
                        @NotBlank @Size(max = 255) String title) {}

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Note create(@Valid @ModelAttribute Input input, @RequestPart("file") MultipartFile file,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        Note item = new Note();
        item.setSubject(input.subject().strip());
        item.setTitle(input.title().strip());
        item.setOwnerId(profile.id());
        item.setOwnerName(profile.name());
        return service.upload(item, file);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long id) {
        Path file = service.getFile(id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .body(new FileSystemResource(file));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        service.deleteNote(id, profile.id());
    }
}
