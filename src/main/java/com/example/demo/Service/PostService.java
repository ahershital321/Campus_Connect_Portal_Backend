package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.Post;
import com.example.demo.Repository.PostRepository;
import com.example.demo.Repository.PostCommentRepository;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class PostService {

    @Autowired
    private PostRepository repository;
    @Autowired
    private PostCommentRepository comments;

    @Value("${app.posts.storage-dir:uploads/posts}")
    private String storageDirectory;

    public Post savePost(Post post) {

        return repository.save(post);
    }

    public Post createPost(Post post, MultipartFile media) {
        boolean hasMedia = media != null && !media.isEmpty();
        if (hasMedia) {
            if (media.getSize() > 25L * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photos and videos must be 25 MB or smaller.");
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
                post.setStoredMediaFileName(storedName);
                post.setMediaFileName(media.getOriginalFilename() == null ? "post media"
                        : Path.of(media.getOriginalFilename()).getFileName().toString());
                post.setMediaType(type);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store post media.", ex);
            }
        }
        String title = post.getTitle() == null ? "" : post.getTitle().strip();
        String content = post.getContent() == null ? "" : post.getContent().strip();
        if (title.isEmpty() && content.isEmpty() && !hasMedia) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Add a title, write a caption or choose a photo/video.");
        }
        if (title.isEmpty()) {
            post.setTitle(hasMedia ? (post.getMediaType().startsWith("video/") ? "Campus video" : "Campus photo")
                    : content.substring(0, Math.min(80, content.length())));
        } else {
            post.setTitle(title);
        }
        post.setContent(content);
        return repository.save(post);
    }

    public Path getMedia(Long id) {
        Post post = getPost(id);
        if (post.getStoredMediaFileName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post media not found.");
        }
        Path directory = Path.of(storageDirectory).toAbsolutePath().normalize();
        Path file = directory.resolve(post.getStoredMediaFileName()).normalize();
        if (!file.startsWith(directory) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Post media not found.");
        }
        return file;
    }

    public List<Post> getAllPosts() {

        return repository.findAll();
    }

    public Post getPost(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found."));
    }

    public void deletePost(Long id, Long ownerId) {
        Post post = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found."));
        if (post.getOwnerId() == null || !post.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the post author can delete it.");
        }
        comments.deleteAll(comments.findByPostIdOrderByIdAsc(id));
        if (post.getStoredMediaFileName() != null) {
            try {
                Files.deleteIfExists(Path.of(storageDirectory).toAbsolutePath().normalize()
                        .resolve(post.getStoredMediaFileName()).normalize());
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not remove post media.", ex);
            }
        }
        repository.delete(post);
    }
}
