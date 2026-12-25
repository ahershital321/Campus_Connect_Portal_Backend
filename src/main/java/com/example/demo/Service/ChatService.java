package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.ChatMessage;
import com.example.demo.Repository.ChatRepository;

import java.util.List;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {

    @Autowired
    private ChatRepository repository;

    @Value("${app.chat.storage-dir:uploads/chat}")
    private String storageDirectory;

    public ChatMessage saveMessage(
            ChatMessage message
    ) {

        return repository.save(message);
    }

    public List<ChatMessage> getAllMessages() {

        return repository.findAll();
    }

    public ChatMessage upload(ChatMessage message, MultipartFile file) {
        if (message.getMessage() != null && message.getMessage().length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Messages must be 2,000 characters or fewer.");
        }
        if (file != null && !file.isEmpty()) {
            if (file.getSize() > 25L * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachments must be 25 MB or smaller.");
            }
            String contentType = file.getContentType();
            if (contentType == null || !(contentType.equals("application/pdf")
                    || List.of("image/jpeg", "image/png", "image/gif", "image/webp",
                               "video/mp4", "video/webm").contains(contentType))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Share an image, video or PDF.");
            }
            String originalName = file.getOriginalFilename();
            try {
                String storedName = UUID.randomUUID().toString();
                Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
                Files.createDirectories(directory);
                file.transferTo(directory.resolve(storedName));
                message.setFileName(originalName == null ? "attachment" : Path.of(originalName).getFileName().toString());
                message.setStoredFileName(storedName);
                message.setMediaType(contentType);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store chat attachment.", ex);
            }
        }
        if ((message.getMessage() == null || message.getMessage().isBlank()) && message.getStoredFileName() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a message or choose an attachment.");
        }
        return repository.save(message);
    }

    public Path getFile(Long id) {
        ChatMessage message = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Message not found."));
        if (message.getStoredFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found.");
        }
        Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
        Path file = directory.resolve(message.getStoredFileName()).normalize();
        if (!file.startsWith(directory) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found.");
        }
        return file;
    }
}
