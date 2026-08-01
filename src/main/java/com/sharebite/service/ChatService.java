package com.sharebite.service;

import com.sharebite.dto.MessageDTO;

import java.util.List;

public interface ChatService {
    MessageDTO sendMessage(Long senderId, Long reservationId, String content);
    List<MessageDTO> getMessages(Long userId, Long reservationId);
}
