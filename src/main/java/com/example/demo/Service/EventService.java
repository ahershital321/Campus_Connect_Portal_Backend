package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.Entity.Event;
import com.example.demo.Repository.EventRepository;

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
public class EventService {

    @Autowired
    private EventRepository repository;

    @Value("${app.events.storage-dir:uploads/events}")
    private String storageDirectory;

    public Event saveEvent(Event event) {

        return repository.save(event);
    }

    public Event createEvent(Event event, MultipartFile media) {
        if (media != null && !media.isEmpty()) {
            if (media.getSize() > 25L * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event photos and videos must be 25 MB or smaller.");
            }
            String type = media.getContentType();
            if (type == null || !List.of("image/jpeg", "image/png", "image/gif", "image/webp",
                    "video/mp4", "video/webm").contains(type)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a JPG, PNG, GIF, WebP, MP4 or WebM file.");
            }
            try {
                String storedName = UUID.randomUUID().toString();
                Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
                Files.createDirectories(directory);
                media.transferTo(directory.resolve(storedName));
                event.setStoredFileName(storedName);
                event.setFileName(media.getOriginalFilename() == null ? "event media"
                        : Path.of(media.getOriginalFilename()).getFileName().toString());
                event.setMediaType(type);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store event media.", ex);
            }
        }
        return repository.save(event);
    }

    public Event getEvent(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found."));
    }

    public java.nio.file.Path getMedia(Long id) {
        Event event = getEvent(id);
        if (event.getStoredFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event media not found.");
        }
        Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
        Path file = directory.resolve(event.getStoredFileName()).normalize();
        if (!file.startsWith(directory) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event media not found.");
        }
        return file;
    }

    public List<Event> getAllEvents() {

        return repository.findAll();
    }
}