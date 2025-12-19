package com.example.courseprifsweb.controllers;

import com.example.courseprifsweb.dto.ChatMessageDTO;
import com.example.courseprifsweb.dto.PostChatMessageRequest;
import com.example.courseprifsweb.model.ChatMessage;
import com.example.courseprifsweb.model.ChatRoom;
import com.example.courseprifsweb.model.FoodOrder;
import com.example.courseprifsweb.model.User;
import com.example.courseprifsweb.repo.ChatMessageRepo;
import com.example.courseprifsweb.repo.ChatRoomRepo;
import com.example.courseprifsweb.repo.FoodOrderRepo;
import com.example.courseprifsweb.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private FoodOrderRepo foodOrderRepo;

    @Autowired
    private ChatRoomRepo chatRoomRepo;

    @Autowired
    private ChatMessageRepo chatMessageRepo;

    @Autowired
    private UserRepo userRepo;


    @GetMapping("/byFoodOrder/{foodOrderId}")
    public ChatRoom getChatByFoodOrder(@PathVariable int foodOrderId) {

        FoodOrder order = foodOrderRepo.findById(foodOrderId)
                .orElseThrow(() -> new RuntimeException("FoodOrder not found"));

        if (order.getChatRoom() != null) {
            return order.getChatRoom();
        }

        ChatRoom chatRoom = new ChatRoom();
        chatRoom.setName("Order #" + order.getId() + " chat");
        chatRoom.setFoodOrder(order);

        chatRoom = chatRoomRepo.save(chatRoom);

        order.setChatRoom(chatRoom);
        foodOrderRepo.save(order);

        return chatRoom;
    }

    // READ messages
    @GetMapping("/{chatRoomId}/messages")
    public List<ChatMessageDTO> getMessages(@PathVariable int chatRoomId) {
        System.out.println("chatRoomId CHAT UPDATE LOL");
        chatRoomRepo.findById(chatRoomId)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found"));

        return chatMessageRepo.findByChatRoomIdOrderByIdAsc(chatRoomId)
                .stream()
                .map(m -> new ChatMessageDTO(
                        m.getId(),
                        m.getText(),
                        m.getSender().getId(),
                        m.getSender().getName(),
                        chatRoomId
                ))
                .collect(Collectors.toList());
    }

    // CREATE
    @PostMapping("/{chatRoomId}/messages")
    public ChatMessageDTO postMessage(
            @PathVariable int chatRoomId,
            @RequestBody PostChatMessageRequest req) {

        if (req == null || req.text == null || req.text.trim().isEmpty()) {
            throw new RuntimeException("Message text is empty");
        }

        ChatRoom chatRoom = chatRoomRepo.findById(chatRoomId)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found"));

        User sender = userRepo.findById(req.senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage msg = new ChatMessage();
        msg.setText(req.text.trim());
        msg.setSender(sender);
        msg.setChatRoom(chatRoom);

        msg = chatMessageRepo.save(msg);

        return new ChatMessageDTO(
                msg.getId(),
                msg.getText(),
                sender.getId(),
                sender.getName(),
                chatRoomId
        );
    }
}

