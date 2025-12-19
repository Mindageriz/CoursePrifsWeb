package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatRoomRepo extends JpaRepository<ChatRoom, Integer> {
    Optional<ChatRoom> findByFoodOrderId(Integer foodOrderId);
}

