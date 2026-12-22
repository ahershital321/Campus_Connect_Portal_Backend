package com.example.demo.Controller;

import java.util.List;
import com.example.demo.Entity.*;
import com.example.demo.Service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    public record Dashboard(AuthController.Profile profile, List<Post> posts, List<Note> notes,
                            List<Event> events, List<ChatMessage> messages) {}

    private final PostService posts;
    private final NoteService notes;
    private final EventService events;
    private final ChatService chat;

    public DashboardController(PostService posts, NoteService notes, EventService events, ChatService chat) {
        this.posts = posts;
        this.notes = notes;
        this.events = events;
        this.chat = chat;
    }

    @GetMapping
    public Dashboard dashboard(@SessionAttribute("profile") AuthController.Profile profile) {
        return new Dashboard(profile, posts.getAllPosts(), notes.getAllNotes(),
                             events.getAllEvents(), chat.getAllMessages());
    }
}
