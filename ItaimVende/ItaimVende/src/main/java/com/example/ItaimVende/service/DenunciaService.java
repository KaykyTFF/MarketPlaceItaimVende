package com.example.ItaimVende.service;

import com.example.ItaimVende.model.Denuncia;
import com.example.ItaimVende.repository.DenunciaRepository;
import org.springframework.stereotype.Service;

/**
 * Regras de negócio da denúncia.
 * Aqui eu faço as validações básicas e mando salvar no repositório.
 */
@Service
public class DenunciaService {

    private final DenunciaRepository repository;

    /**
     * Injeta o repositório de denúncias.
     *
     * @param repository repositório usado para persistir denúncias
     */
    public DenunciaService(DenunciaRepository repository) {
        this.repository = repository;
    }

    /**
     * Cria uma denúncia aplicando algumas validações simples.
     *
     * <p>Regras usadas:</p>
     * <ul>
     *   <li>não deixa o usuário denunciar ele mesmo</li>
     *   <li>se tiver anuncioId, o alvo é o anúncio, senão é o usuário</li>
     * </ul>
     *
     * @param denuncia dados da denúncia
     * @throws RuntimeException quando o denunciante e o denunciado são o mesmo usuário
     */
    public void criarDenuncia(Denuncia denuncia) {
        // não faz sentido denunciar a si mesmo
        if (denuncia.getDenuncianteId().equals(denuncia.getDenunciadoId())) {
            throw new RuntimeException("Você não pode denunciar a si mesmo.");
        }

        // se veio anuncioId, a denúncia é do anúncio, se não, é do usuário
        if (denuncia.getAnuncioId() != null) {
            denuncia.setTipoAlvo("ANUNCIO");
        } else {
            denuncia.setTipoAlvo("USUARIO");
        }

        repository.salvar(denuncia);
    }
}