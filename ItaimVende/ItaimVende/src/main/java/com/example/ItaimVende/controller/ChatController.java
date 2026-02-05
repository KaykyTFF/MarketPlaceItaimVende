package com.example.ItaimVende.controller;

import com.example.ItaimVende.dto.ChatResumoDTO;
import com.example.ItaimVende.model.ChatMessage;
import com.example.ItaimVende.model.MessageStatus;
import com.example.ItaimVende.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador que cuida do Chat.
 * Mistura WebSocket (para mensagens em tempo real) e REST (para histórico e listas).
 */
@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatService chatService;

    /**
     * Recebe a mensagem via WebSocket.
     * Salva no banco e encaminha para os tópicos de quem enviou e de quem recebe.
     */
    @MessageMapping("/chat")
    public void processMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessage.setStatus(MessageStatus.ENVIADO);
        ChatMessage savedMsg = chatService.save(chatMessage);

        // Envia para o destinatário e para o remetente (para atualizar a tela dele também)
        messagingTemplate.convertAndSend("/topic/user/" + savedMsg.getRecipientId(), savedMsg);
        messagingTemplate.convertAndSend("/topic/user/" + savedMsg.getSenderId(), savedMsg);
    }


    /**
     * Carrega as mensagens antigas de uma conversa específica.
     * Retorna uma lista JSON.
     */
    @GetMapping("/api/chat/historico/{productId}/{userId}/{outroUserId}")
    @ResponseBody
    public List<ChatMessage> getHistorico(
            @PathVariable Long productId,
            @PathVariable Long userId,
            @PathVariable Long outroUserId) {

        return chatService.buscarHistorico(productId, userId, outroUserId);
    }

    /**
     * Retorna a lista de todas as conversas que o usuário tem.
     * Usado para montar a barra lateral do chat.
     */
    @GetMapping("/api/chat/meus-chats/{userId}")
    @ResponseBody
    public List<ChatResumoDTO> getMeusChats(@PathVariable Long userId) {
        return chatService.listarMeusChats(userId);
    }

    /**
     * Deleta uma conversa inteira para um usuário específico.
     */
    @DeleteMapping("/api/chat/{chatId}/usuario/{usuarioId}")
    @ResponseBody
    public org.springframework.http.ResponseEntity<Void> deletarConversa(
            @PathVariable String chatId,
            @PathVariable Long usuarioId) {

        chatService.deletarConversa(chatId, usuarioId);
        return org.springframework.http.ResponseEntity.ok().build();
    }

    /**
     * Marca todas as mensagens de um chat como lidas.
     */
    @PutMapping("/api/chat/{chatId}/ler/{usuarioId}")
    @ResponseBody
    public ResponseEntity<Void> marcarComoLida(
            @PathVariable String chatId,
            @PathVariable Long usuarioId) {

        chatService.marcarMensagensComoLidas(chatId, usuarioId);
        return ResponseEntity.ok().build();
    }
}