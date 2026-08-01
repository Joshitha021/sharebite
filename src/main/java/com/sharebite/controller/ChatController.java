package com.sharebite.controller;

import com.sharebite.dto.MessageDTO;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/{reservationId}/messages")
    public ResponseEntity<MessageDTO> send(@AuthenticationPrincipal UserPrincipal principal,
                                            @PathVariable Long reservationId,
                                            @RequestBody Map<String, String> body) {
        String content = body.get("content");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.sendMessage(principal.getUserId(), reservationId, content));
    }

    /** Frontend polls this every few seconds for a lightweight "real-time" feel. */
    @GetMapping("/{reservationId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable Long reservationId) {
        return ResponseEntity.ok(chatService.getMessages(principal.getUserId(), reservationId));
    }
}
