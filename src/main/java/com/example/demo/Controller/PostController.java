package com.example.demo.Controller;

import com.example.demo.Entity.Post;
import com.example.demo.Service.PostService;
import com.example.demo.Entity.PostComment;
import com.example.demo.Repository.PostCommentRepository;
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
    private final PostCommentRepository comments;

    public PostController(PostService service, PostCommentRepository comments) {
        this.service = service;
        this.comments = comments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@Valid @RequestBody Input input,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        Post item = new Post();
        item.setTitle(input.title().strip());
        item.setContent(input.content().strip());
        item.setAuthor(profile.name());
        item.setOwnerId(profile.id());
        return service.savePost(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        service.deletePost(id, profile.id());
    }

    @PostMapping("/{id}/like")
    public Post like(@PathVariable Long id) {
        Post post = service.getPost(id);
        post.setLikes(post.getLikes() + 1);
        return service.savePost(post);
    }

    @GetMapping("/{id}/comments")
    public java.util.List<PostComment> comments(@PathVariable Long id) {
        service.getPost(id);
        return comments.findByPostIdOrderByIdAsc(id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public PostComment comment(@PathVariable Long id, @Valid @RequestBody CommentInput input,
                               @SessionAttribute("profile") AuthController.Profile profile) {
        service.getPost(id);
        PostComment comment = new PostComment();
        comment.setPostId(id);
        comment.setOwnerId(profile.id());
        comment.setAuthor(profile.name());
        comment.setContent(input.content().strip());
        return comments.save(comment);
    }

    public record CommentInput(@NotBlank @Size(max = 1000) String content) {}
}
