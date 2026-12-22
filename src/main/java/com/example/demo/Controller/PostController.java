package com.example.demo.Controller;

import com.example.demo.Entity.Post;
import com.example.demo.Service.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    public record Input(@NotBlank @Size(max = 255) String title,
                        @NotBlank @Size(max = 255) String content) {}

    private final PostService service;

    public PostController(PostService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@Valid @RequestBody Input input,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        Post item = new Post();
        item.setTitle(input.title().strip());
        item.setContent(input.content().strip());
        item.setAuthor(profile.name());
        return service.savePost(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deletePost(id);
    }
}
