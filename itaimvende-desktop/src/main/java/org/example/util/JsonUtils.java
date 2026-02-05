package org.example.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Utilitário central para manipulação de dados JSON utilizando a biblioteca Jackson
 * Garante uma configuração única para serialização de datas e tipos complexos em toda a aplicação
 */
public final class JsonUtils {

    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.registerModule(new JavaTimeModule());
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private JsonUtils() {}

    /**
     * Disponibiliza a instância global do ObjectMapper configurado
     * Útil para casos onde é necessário acesso direto às configurações avançadas do Jackson
     *
     * @return A instância única do mapeador
     */
    public static ObjectMapper getMapper() {
        return MAPPER;
    }

    // --- Métodos Auxiliares para as APIs ---

    /**
     * Converte qualquer objeto Java para sua representação em string JSON
     * Lança uma exceção de tempo de execução caso a conversão falhe
     *
     * @param object O objeto a ser serializado
     * @return A string JSON resultante
     */
    public static String toJson(Object object) {
        try {
            return MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao converter objeto para JSON", e);
        }
    }

    /**
     * Reconstrói um objeto Java a partir de uma string JSON baseando-se na classe fornecida
     *
     * @param json A string contendo os dados
     * @param clazz A classe de destino para o mapeamento
     * @param <T> O tipo genérico do retorno
     * @return A instância do objeto populada
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erro ao converter JSON para objeto", e);
        }
    }

    /**
     * Converte um array JSON diretamente para uma lista tipada de objetos Java
     * Útil para processar respostas de API que retornam coleções de itens
     *
     * @param json A string JSON representando o array
     * @param arrayClass A classe do array do tipo desejado
     * @param <T> O tipo dos elementos da lista
     * @return Uma lista imutável contendo os elementos desserializados ou uma lista vazia em caso de erro
     */
    public static <T> List<T> fromJsonToList(String json, Class<T[]> arrayClass) {
        try {
            T[] array = MAPPER.readValue(json, arrayClass);
            return List.of(array);
        } catch (IOException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}