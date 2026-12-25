package com.example.demo.Controller;

import com.example.demo.Entity.Post;
import com.example.demo.Service.PostService;
import com.example.demo.Entity.PostComment;
import com.example.demo.Repository.PostCommentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    public record Input(@Size(max = 255) String title,
                        @Size(max = 255) String content) {}

    private final PostService service;
    private final PostCommentRepository comments;

    public PostController(PostService service, PostCommentRepository comments) {
        this.service = service;
        this.comments = comments;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@Valid @ModelAttribute Input input, @RequestPart(value = "media", required = false) MultipartFile media,
                       @SessionAttribute("profile") AuthController.Profile profile) {
        Post item = new Post();
        item.setTitle(input.title());
        item.setContent(input.content());
        item.setAuthor(profile.name());
        item.setOwnerId(profile.id());
        return service.createPost(item, media);
    }

    @GetMapping("/{id}/media")
    public ResponseEntity<FileSystemResource> media(@PathVariable Long id) {
        Post post = service.getPost(id);
        Path file = service.getMedia(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(post.getMediaType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\""
                        + post.getMediaFileName().replace("\"", "") + "\"")
                .body(new FileSystemResource(file));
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
