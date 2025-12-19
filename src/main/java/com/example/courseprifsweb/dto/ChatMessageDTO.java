package com.example.courseprifsweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ChatMessageDTO {
    private int id;
    private String text;
    private int senderId;
    private String senderName;
    private int chatRoomId;
}
