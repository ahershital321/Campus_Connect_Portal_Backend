package com.example.demo.Controller;

import com.example.demo.Entity.Event;
import com.example.demo.Service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import java.nio.file.Path;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/events")
public class EventController {
    public record Input(@NotBlank @Size(max = 255) String title,
                        @NotBlank @Size(max = 255) String description,
                        @NotNull LocalDate date) {}

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @ModelAttribute Input input, @RequestPart(value = "media", required = false) MultipartFile media) {
        Event item = new Event();
        item.setTitle(input.title().strip());
        item.setDescription(input.description().strip());
        item.setDate(input.date().toString());
        return service.createEvent(item, media);
    }

    @GetMapping("/{id}/media")
    public ResponseEntity<FileSystemResource> media(@PathVariable Long id) {
        Event item = service.getEvent(id);
        Path file = service.getMedia(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(item.getMediaType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\""
                        + item.getFileName().replace("\"", "") + "\"")
                .body(new FileSystemResource(file));
    }
}
