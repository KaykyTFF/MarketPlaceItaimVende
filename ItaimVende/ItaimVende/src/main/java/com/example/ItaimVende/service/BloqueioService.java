package com.example.ItaimVende.service;

import com.example.ItaimVende.repository.BloqueioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pelo bloqueio entre usuários.
 * Usado para impedir contato ou visualização.
 */
@Service
public class BloqueioService {

    @Autowired
    private BloqueioRepository repository;

    /**
     * Bloqueia um usuário.
     *
     * @param bloqueadorId quem está bloqueando
     * @param bloqueadoId quem será bloqueado
     */
    public void bloquear(Long bloqueadorId, Long bloqueadoId) {
        repository.bloquear(bloqueadorId, bloqueadoId);
    }

    /**
     * Remove o bloqueio entre usuários.
     *
     * @param bloqueadorId quem bloqueou
     * @param bloqueadoId quem foi bloqueado
     */
    public void desbloquear(Long bloqueadorId, Long bloqueadoId) {
        repository.desbloquear(bloqueadorId, bloqueadoId);
    }

    /**
     * Verifica se existe bloqueio entre dois usuários.
     *
     * @param usuario1 id do primeiro usuário
     * @param usuario2 id do segundo usuário
     * @return true se existir bloqueio
     */
    public boolean existeBloqueio(Long usuario1, Long usuario2) {
        return repository.existeBloqueioEntre(usuario1, usuario2);
    }
}