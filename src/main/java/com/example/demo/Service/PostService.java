package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.Post;
import com.example.demo.Repository.PostRepository;

import java.util.List;

@Service
public class PostService {

    @Autowired
    private PostRepository repository;

    public Post savePost(Post post) {

        return repository.save(post);
    }

    public List<Post> getAllPosts() {

        return repository.findAll();
    }

    public void deletePost(Long id) {

        repository.deleteById(id);
    }
}