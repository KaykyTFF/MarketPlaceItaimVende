package com.example.ItaimVende.service;

import com.example.ItaimVende.model.ChatMessage;
import com.example.ItaimVende.repository.ChatRepository;
import com.example.ItaimVende.dto.ChatResumoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serviço responsável pelas regras do chat entre usuários.
 * Aqui ficam as regras de criação de sala, envio e leitura de mensagens.
 */
@Service
public class ChatService {

    @Autowired
    private ChatRepository repository;

    /**
     * Salva uma mensagem no chat.
     * Antes de salvar, garante que o chatId seja sempre o mesmo para os usuários.
     *
     * @param chatMessage mensagem enviada
     * @return mensagem salva
     */
    public ChatMessage save(ChatMessage chatMessage) {
        // Gera ou recupera o id da sala do chat
        String salaId = obterOuCriarSala(
                chatMessage.getSenderId(),
                chatMessage.getRecipientId(),
                chatMessage.getProductId()
        );

        chatMessage.setChatId(salaId);
        return repository.salvarMensagem(chatMessage);
    }

    /**
     * Gera o id da sala do chat sempre no mesmo padrão.
     * A ordem dos usuários não muda o resultado.
     *
     * @param usuarioA id de um usuário
     * @param usuarioB id do outro usuário
     * @param productId id do anúncio
     * @return chatId gerado
     */
    public String obterOuCriarSala(Long usuarioA, Long usuarioB, Long productId) {
        long menorId = Math.min(usuarioA, usuarioB);
        long maiorId = Math.max(usuarioA, usuarioB);

        String chatIdGerado = productId + "_" + menorId + "_" + maiorId;

        repository.criarSala(chatIdGerado, usuarioA, usuarioB, productId);

        return chatIdGerado;
    }

    /**
     * Lista todas as conversas de um usuário.
     *
     * @param usuarioId id do usuário logado
     * @return lista de conversas resumidas
     */
    public List<ChatResumoDTO> listarMeusChats(Long usuarioId) {
        return repository.listarConversasDoUsuario(usuarioId);
    }

    /**
     * Busca o histórico completo de mensagens de um chat.
     *
     * @param productId id do anúncio
     * @param userId id do usuário logado
     * @param outroUserId id do outro usuário
     * @return lista de mensagens
     */
    public List<ChatMessage> buscarHistorico(Long productId, Long userId, Long outroUserId) {
        String chatId = obterOuCriarSala(userId, outroUserId, productId);
        System.out.println("🔍 Buscando histórico filtrado para usuário " + userId + " no chat: " + chatId);

        // Passamos o userId para filtrar o que ele deletou
        return repository.buscarHistorico(chatId, userId);
    }

    /**
     * Remove a conversa apenas para um usuário.
     *
     * @param chatId id do chat
     * @param usuarioId id do usuário
     */
    public void deletarConversa(String chatId, Long usuarioId) {
        repository.deletarSalaDoUsuario(chatId, usuarioId);
    }

    /**
     * Marca as mensagens do chat como lidas.
     *
     * @param chatId id do chat
     * @param usuarioId id do usuário
     */
    public void marcarMensagensComoLidas(String chatId, Long usuarioId) {
        repository.marcarComoLida(chatId, usuarioId);
    }
}