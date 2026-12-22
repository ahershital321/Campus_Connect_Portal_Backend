package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.Entity.Event;
import com.example.demo.Repository.EventRepository;

import java.util.List;

@Service
public class EventService {

    @Autowired
    private EventRepository repository;

    public Event saveEvent(Event event) {

        return repository.save(event);
    }

    public List<Event> getAllEvents() {

        return repository.findAll();
    }
}