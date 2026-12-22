package com.example.demo.Controller;

import com.example.demo.Entity.ChatMessage;
import com.example.demo.Service.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class ChatController {
    public record Input(@NotBlank @Size(max = 255) String message) {}

    private final ChatService service;

    public ChatController(ChatService service) {
        this.service = service;
    }

    @GetMapping
    public java.util.List<ChatMessage> messages() {
        return service.getAllMessages();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessage create(@Valid @RequestBody Input input,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        ChatMessage item = new ChatMessage();
        item.setMessage(input.message().strip());
        item.setSender(profile.name());
        return service.saveMessage(item);
    }
}
