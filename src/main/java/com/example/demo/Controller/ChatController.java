package com.example.demo.Controller;

import com.example.demo.Entity.ChatMessage;
import com.example.demo.Service.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.example.demo.Entity.ChatMessage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class ChatController {
    public record Input(@Size(max = 2000) String message) {}

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @GetMapping
    public java.util.List<ChatMessage> messages() {
        return service.getAllMessages();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessage create(@Valid @ModelAttribute Input input, @RequestPart(value = "file", required = false) MultipartFile file,
                              @SessionAttribute("profile") AuthController.Profile profile) {
        ChatMessage item = new ChatMessage();
        item.setMessage(input.message() == null ? "" : input.message().strip());
        item.setSender(profile.name());
        return service.upload(item, file);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long id) {
        Path file = service.getFile(id);
        ChatMessage message = service.getAllMessages().stream()
                .filter(item -> item.getId().equals(id)).findFirst().orElseThrow();
        MediaType mediaType = MediaType.parseMediaType(message.getMediaType());
        String disposition = mediaType.equals(MediaType.APPLICATION_PDF) ? "attachment" : "inline";
        return ResponseEntity.ok().contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition + "; filename=\"" + message.getFileName().replace("\"", "") + "\"")
                .body(new FileSystemResource(file));
    }
}
