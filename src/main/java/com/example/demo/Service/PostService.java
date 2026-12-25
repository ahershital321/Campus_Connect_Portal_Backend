package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.Post;
import com.example.demo.Repository.PostRepository;
import com.example.demo.Repository.PostCommentRepository;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {

    @Autowired
    private PostRepository repository;
    @Autowired
    private PostCommentRepository comments;

    public Post savePost(Post post) {

        return repository.save(post);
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
        repository.delete(post);
    }
}
