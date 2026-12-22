package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.Note;
import com.example.demo.Repository.NoteRepository;

import java.util.List;

@Service
public class NoteService {

@Autowired
private NoteRepository repository;

public Note saveNote(Note note) {

    return repository.save(note);
}

public List<Note> getAllNotes() {

    return repository.findAll();
}

public void deleteNote(Long id) {

    repository.deleteById(id);
}


}
