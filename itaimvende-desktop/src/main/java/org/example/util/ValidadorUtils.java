package org.example.util;

public class ValidadorUtils {

    /**
     * Realiza o cálculo dos dígitos verificadores para confirmar a validade do documento
     * Remove caracteres não numéricos antes de processar o algoritmo de validação matemática
     *
     * * @param cpf A string contendo o documento com ou sem pontuação
     * @return Verdadeiro se os dígitos verificadores coincidirem com o cálculo
     */
    public static boolean isCPFValido(String cpf) {
        cpf = cpf.replaceAll("[^0-9]", "");

        if (cpf.length() != 11) return false;
        if (cpf.matches("(\\d)\\1{10}")) return false;

        try {
            int soma = 0, peso = 10;
            for (int i = 0; i < 9; i++) {
                soma += (cpf.charAt(i) - '0') * peso--;
            }
            int r = 11 - (soma % 11);
            char dig10 = (r >= 10) ? '0' : (char) (r + '0');

            soma = 0;
            peso = 11;
            for (int i = 0; i < 10; i++) {
                soma += (cpf.charAt(i) - '0') * peso--;
            }
            r = 11 - (soma % 11);
            char dig11 = (r >= 10) ? '0' : (char) (r + '0');

            return (dig10 == cpf.charAt(9)) && (dig11 == cpf.charAt(10));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verifica se a senha atende aos requisitos mínimos de segurança
     * Exige pelo menos 8 caracteres incluindo letras maiúsculas minúsculas e símbolos
     *
     * * @param senha A credencial a ser analisada
     * @return Verdadeiro apenas se todos os critérios de complexidade forem atendidos
     */
    public static boolean isSenhaForte(String senha) {
        if (senha == null || senha.length() < 8) return false;

        boolean temMaiuscula = senha.chars().anyMatch(Character::isUpperCase);
        boolean temMinuscula = senha.chars().anyMatch(Character::isLowerCase);
        boolean temSimbolo = senha.chars().anyMatch(c -> !Character.isLetterOrDigit(c));

        return temMaiuscula && temMinuscula && temSimbolo;
    }

    /**
     * Valida a sintaxe do endereço de email utilizando expressões regulares
     * Garante que o texto possua o formato padrão com usuário domínio e extensão
     * * @param email O endereço eletrônico a ser verificado
     * @return Verdadeiro se o formato corresponder ao padrão de email
     */
    public static boolean isEmailValido(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    /**
     * Transforma uma data do formato brasileiro dia mês ano para o padrão ISO internacional
     * Utilizado para preparar dados de interface para envio ao banco de dados ou API
     * * @param dataBR String da data no formato dd/MM/yyyy
     * @return String formatada como yyyy-MM-dd ou nulo se a entrada for inválida
     */
    public static String converterDataParaAPI(String dataBR) {
        if (dataBR == null || !dataBR.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return null;
        }
        String[] partes = dataBR.split("/");
        return partes[2] + "-" + partes[1] + "-" + partes[0];
    }
}