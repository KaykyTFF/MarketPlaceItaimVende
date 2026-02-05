package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * Representa uma mensagem trocada no chat.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatMessage {

    private Long id;
    private String chatId;
    private Long senderId;
    private Long recipientId;
    private String content;
    private Long productId;

    // Informações de controle da mensagem
    private LocalDateTime timestamp;
    private MessageStatus status;

    // Necessário para desserialização do JSON
    public ChatMessage() {}

    /**
     * Cria uma mensagem com status inicial enviado.
     */
    public ChatMessage(Long senderId, Long recipientId, String content) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.status = MessageStatus.ENVIADO;
    }

    // Getters e setters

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

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
}
