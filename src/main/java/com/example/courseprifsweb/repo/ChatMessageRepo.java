package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepo extends JpaRepository<ChatMessage, Integer> {
    List<ChatMessage> findByChatRoomIdOrderByIdAsc(Integer chatRoomId);
}
