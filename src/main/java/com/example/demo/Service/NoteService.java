package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.Note;
import com.example.demo.Repository.NoteRepository;

import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NoteService {

@Autowired
private NoteRepository repository;

@Value("${app.notes.storage-dir:uploads/notes}")
private String storageDirectory;

public Note saveNote(Note note) {

    return repository.save(note);
}

public Note upload(Note note, MultipartFile file) {
    if (file == null || file.isEmpty() || file.getSize() > 10L * 1024 * 1024) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a PDF file up to 10 MB.");
    }
    String originalName = file.getOriginalFilename();
    if (originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are accepted.");
    }
    try {
        byte[] header = file.getBytes();
        if (header.length < 5 || header[0] != '%' || header[1] != 'P' || header[2] != 'D' || header[3] != 'F' || header[4] != '-') {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected file is not a valid PDF.");
        }
        String storedName = UUID.randomUUID() + ".pdf";
        Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        file.transferTo(directory.resolve(storedName));
        note.setFileName(Path.of(originalName).getFileName().toString());
        note.setStoredFileName(storedName);
        return repository.save(note);
    } catch (IOException ex) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the PDF.", ex);
    }
}

public Path getFile(Long id) {
    Note note = repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found."));
    if (note.getStoredFileName() == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This note does not have an uploaded PDF.");
    }
    Path file = Path.of(storageDirectory).toAbsolutePath().normalize().resolve(note.getStoredFileName()).normalize();
    if (!file.startsWith(Path.of(storageDirectory).toAbsolutePath().normalize()) || !Files.isRegularFile(file)) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "PDF file not found.");
    }
    return file;
}

public List<Note> getAllNotes() {

    return repository.findAll();
}

public void deleteNote(Long id, Long ownerId) {
    Note note = repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found."));
    if (note.getOwnerId() == null || !note.getOwnerId().equals(ownerId)) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the person who shared this note can delete it.");
    }
        if (note.getStoredFileName() != null) {
            try {
                Files.deleteIfExists(Path.of(storageDirectory).toAbsolutePath().normalize()
                        .resolve(note.getStoredFileName()).normalize());
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Could not remove the PDF.", ex);
            }
        }
    repository.delete(note);
}


}
