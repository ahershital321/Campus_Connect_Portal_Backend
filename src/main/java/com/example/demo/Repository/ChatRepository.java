package com.example.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.ChatMessage;

public interface ChatRepository
        extends JpaRepository<ChatMessage, Long> {
}
