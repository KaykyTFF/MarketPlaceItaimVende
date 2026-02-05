package com.example.ItaimVende.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pelo envio de emails do sistema.
 * Usado para confirmação de conta e recuperação de senha.
 */
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private static final String REMETENTE = "itaimvende@gmail.com";

    /**
     * Construtor da classe.
     * O JavaMailSender é injetado pelo Spring.
     *
     * @param mailSender componente usado para enviar emails
     */
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envia o código de confirmação de cadastro para o email do usuário.
     * O envio é feito de forma assíncrona para não travar a aplicação.
     *
     * @param destinatario email do usuário
     * @param codigo código de verificação
     */
    @Async
    public void enviarCodigoConfirmacao(String destinatario, String codigo) {
        // Cria a mensagem de email simples
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(REMETENTE);
        message.setTo(destinatario);
        message.setSubject("Código de Verificação - ItaimVende");
        message.setText("Olá!\n\n" +
                "Seu código de verificação para criar a conta é:\n\n" +
                codigo + "\n\n" +
                "Digite este código no aplicativo para concluir seu cadastro.");

        // Envia o email
        mailSender.send(message);
    }

    /**
     * Envia o email de recuperação de senha com um código temporário.
     * O envio também é assíncrono.
     *
     * @param destinatario email do usuário
     * @param token código para redefinição de senha
     */
    @Async
    public void enviarEmailRecuperacao(String destinatario, String token) {
        // Monta a mensagem de recuperação
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(REMETENTE);
        message.setTo(destinatario);
        message.setSubject("Recuperação de Senha - ItaimVende");
        message.setText("Você solicitou a redefinição de senha.\n\n" +
                "Copie e cole este código no aplicativo:\n\n" +
                token + "\n\n" +
                "Este código expira em 30 minutos.");

        // Envia o email
        mailSender.send(message);
    }
}