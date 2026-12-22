package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.ChatMessage;
import com.example.demo.Repository.ChatRepository;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatRepository repository;

    public ChatMessage saveMessage(
            ChatMessage message
    ) {

        return repository.save(message);
    }

    public List<ChatMessage> getAllMessages() {

        return repository.findAll();
    }
}
