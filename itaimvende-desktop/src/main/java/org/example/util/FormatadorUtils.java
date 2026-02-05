package org.example.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Centraliza a logica de formatacao e conversao de dados textuais do sistema
 * Trata valores monetarios datas e mascaras de documentos
 */
public class FormatadorUtils {

    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Converte um valor numerico para o formato de moeda brasileiro
     * Retorna uma string padrao caso o valor seja nulo
     *
     * @param valor O numero decimal a ser formatado
     * @return String formatada com simbolo de moeda e virgula
     */
    public static String formatarPreco(Double valor) {
        if (valor == null) {
            return "R$ 0,00";
        }
        return String.format("R$ %.2f", valor).replace(".", ",");
    }

    /**
     * Combina cidade e estado em uma unica string legivel
     * Trata casos onde um dos campos pode estar ausente
     *
     * @param cidade Nome da cidade
     * @param estado Sigla ou nome do estado
     * @return Texto concatenado formatado
     */
    public static String formatarLocalizacao(String cidade, String estado) {
        StringBuilder sb = new StringBuilder();

        if (cidade != null && !cidade.isEmpty()) {
            sb.append(cidade);
        } else {
            sb.append("Local n/d");
        }

        if (estado != null && !estado.isEmpty()) {
            sb.append(" - ").append(estado);
        }

        return sb.toString();
    }

    /**
     * Interpreta uma string de valor monetario e converte para Double
     * Remove caracteres nao numericos e normaliza a pontuacao decimal
     *
     * @param texto String contendo o valor digitado pelo usuario
     * @return Valor numerico ou nulo em caso de erro na conversao
     */
    public static Double parsePreco(String texto) {
        if (texto == null || texto.isEmpty()) {
            return null;
        }
        try {
            String limpo = texto.replace(",", ".").replaceAll("[^0-9.]", "");
            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Formata objetos de data para o padrao brasileiro dia mes ano
     *
     * @param data Objeto contendo a data a ser processada
     * @return String formatada ou o proprio texto original em caso de falha
     */
    public static String formatarDataBr(Object data) {
        if (data == null) return null;
        try {
            LocalDate localDate = LocalDate.parse(data.toString());
            return localDate.format(FORMATO_BR);
        } catch (Exception e) {
            return data.toString();
        }
    }

    /**
     * Aplica mascara de censura no CPF ocultando os digitos centrais
     * Retorna o formato mascarado padrao se o tamanho do documento for invalido
     *
     * @param cpf String contendo o documento original
     * @return CPF com caracteres ocultos por asteriscos
     */
    public static String censurarCpf(String cpf) {
        if (cpf == null || cpf.isEmpty()) {
            return null;
        }
        String cpfLimpo = cpf.replaceAll("[^0-9]", "");
        if (cpfLimpo.length() != 11) {
            return "***.***.***-**";
        }
        return cpfLimpo.substring(0, 3) + ".***.***-" + cpfLimpo.substring(9, 11);
    }

    /**
     * Verifica se uma string possui valor valido ou retorna um texto padrao
     * Util para evitar exibicao de valores nulos na interface
     *
     * @param valor String a ser verificada
     * @param padrao Valor a ser retornado caso a string principal seja invalida
     * @return A string original ou o valor padrao definido
     */
    public static String valorOuPadrao(String valor, String padrao) {
        return (valor != null && !valor.isEmpty()) ? valor : padrao;
    }
}