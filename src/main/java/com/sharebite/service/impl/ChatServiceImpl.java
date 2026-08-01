package com.sharebite.service.impl;

import com.sharebite.dto.MessageDTO;
import com.sharebite.entity.Message;
import com.sharebite.entity.Reservation;
import com.sharebite.entity.User;
import com.sharebite.enums.NotificationType;
import com.sharebite.exception.BadRequestException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.MessageRepository;
import com.sharebite.repository.ReservationRepository;
import com.sharebite.repository.UserRepository;
import com.sharebite.service.ChatService;
import com.sharebite.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public MessageDTO sendMessage(Long senderId, Long reservationId, String content) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        Long donorId = reservation.getListing().getDonor().getUserId();
        Long receiverId = reservation.getReceiver().getUserId();

        if (!senderId.equals(donorId) && !senderId.equals(receiverId)) {
            throw new BadRequestException("You are not part of this conversation");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Message message = Message.builder()
                .reservation(reservation)
                .sender(sender)
                .content(content)
                .build();
        message = messageRepository.save(message);

        Long recipientId = senderId.equals(donorId) ? receiverId : donorId;
        notificationService.send(recipientId, NotificationType.MESSAGE,
                "New message from " + sender.getFullName(),
                content.length() > 80 ? content.substring(0, 80) + "..." : content,
                reservationId);

        return toDTO(message);
    }

    @Override
    public List<MessageDTO> getMessages(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        Long donorId = reservation.getListing().getDonor().getUserId();
        Long receiverId = reservation.getReceiver().getUserId();
        if (!userId.equals(donorId) && !userId.equals(receiverId)) {
            throw new BadRequestException("You are not part of this conversation");
        }

        return messageRepository.findByReservation_ReservationIdOrderBySentAtAsc(reservationId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private MessageDTO toDTO(Message m) {
        return MessageDTO.builder()
                .messageId(m.getMessageId())
                .reservationId(m.getReservation().getReservationId())
                .senderId(m.getSender().getUserId())
                .senderName(m.getSender().getFullName())
                .content(m.getContent())
                .isRead(m.getIsRead())
                .sentAt(m.getSentAt())
                .build();
    }
}
