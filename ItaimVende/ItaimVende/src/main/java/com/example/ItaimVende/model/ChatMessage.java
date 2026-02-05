package com.example.ItaimVende.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * Modelo de uma mensagem de chat.
 * Contém o conteúdo do texto, quem enviou, quem recebe e quando foi enviada.
 */
public class ChatMessage {
    private Long id;
    private String chatId;
    private Long senderId;
    private Long recipientId;
    private String content;

    // Anotação importante para garantir que a data vá como texto no JSON
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime timestamp;

    private MessageStatus status;
    private boolean isTyping;
    private Long productId;

    public ChatMessage() {}

    public ChatMessage(Long senderId, Long recipientId, String content, boolean isTyping) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.content = content;
        this.isTyping = isTyping;
        this.timestamp = LocalDateTime.now();
    }

    //Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public MessageStatus getStatus() { return status; }
    public void setStatus(MessageStatus status) { this.status = status; }
    public boolean isTyping() { return isTyping; }
    public void setTyping(boolean typing) { isTyping = typing; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
}