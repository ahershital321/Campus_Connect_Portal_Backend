package com.example.demo.Controller;

import com.example.demo.Entity.Event;
import com.example.demo.Service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @RequestBody Input input) {
        Event item = new Event();
        item.setTitle(input.title().strip());
        item.setDescription(input.description().strip());
        item.setDate(input.date().toString());
        return service.saveEvent(item);
    }
}
