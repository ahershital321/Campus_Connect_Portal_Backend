package com.example.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.Post;

public interface PostRepository
        extends JpaRepository<Post, Long> {
    java.util.Optional<Post> findByIdAndOwnerId(Long id, Long ownerId);
	
	
}
