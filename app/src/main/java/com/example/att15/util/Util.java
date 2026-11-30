package com.example.att15.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Máscaras, formatação e validações (CPF, telefone, CEP e valores monetários).
 * Classe sem dependência do Android, para permitir testes unitários locais.
 * As regras de validação são as mesmas do backend (controller/validacao.php).
 */
public final class Util {

    public static final String MASCARA_CPF = "000.000.000-00";
    public static final String MASCARA_CEP = "00000-000";
    public static final String MASCARA_TELEFONE_FIXO = "(00) 0000-0000";
    public static final String MASCARA_TELEFONE_CELULAR = "(00) 00000-0000";

    /** decimal(10,2): no máximo 10 dígitos, ou seja, 99.999.999,99. */
    public static final int MAX_DIGITOS_MOEDA = 10;

    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private Util() {
    }

    public static String apenasDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /**
     * Aplica a máscara aos dígitos. Cada '0' da máscara recebe um dígito; os demais caracteres
     * são literais, inseridos somente enquanto ainda houver dígitos a exibir.
     */
    public static String aplicarMascara(String digitos, String mascara) {
        StringBuilder resultado = new StringBuilder();
        int posicao = 0;
        for (int i = 0; i < mascara.length() && posicao < digitos.length(); i++) {
            char c = mascara.charAt(i);
            if (c == '0') {
                resultado.append(digitos.charAt(posicao++));
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }

    public static String mascaraTelefone(String digitos) {
        return digitos.length() > 10 ? MASCARA_TELEFONE_CELULAR : MASCARA_TELEFONE_FIXO;
    }

    /** Formata valores completos vindos do banco; valores fora do padrão são exibidos como estão. */
    public static String formatarCpf(String valor) {
        String digitos = apenasDigitos(valor);
        if (digitos.length() == 11) {
            return aplicarMascara(digitos, MASCARA_CPF);
        }
        return valor == null ? "" : valor;
    }

    public static String formatarTelefone(String valor) {
        String digitos = apenasDigitos(valor);
        if (digitos.length() == 10 || digitos.length() == 11) {
            return aplicarMascara(digitos, mascaraTelefone(digitos));
        }
        return valor == null ? "" : valor;
    }

    public static String formatarCep(String valor) {
        String digitos = apenasDigitos(valor);
        if (digitos.length() == 8) {
            return aplicarMascara(digitos, MASCARA_CEP);
        }
        return valor == null ? "" : valor;
    }

    /** Ex.: 1234.5 -> "R$ 1.234,50". */
    public static String formatarMoeda(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat formato = NumberFormat.getNumberInstance(LOCALE_BR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return "R$ " + formato.format(valor);
    }

    /**
     * Máscara de digitação monetária: os dígitos entram pelas casas decimais
     * ("1" -> "R$ 0,01"; "12" -> "R$ 0,12"; "1234" -> "R$ 12,34").
     */
    public static String formatarMoedaDigitada(String texto) {
        String digitos = apenasDigitos(texto);
        if (digitos.isEmpty()) {
            return "";
        }
        if (digitos.length() > MAX_DIGITOS_MOEDA) {
            digitos = digitos.substring(0, MAX_DIGITOS_MOEDA);
        }
        return formatarMoeda(new BigDecimal(new BigInteger(digitos), 2));
    }

    /** Converte o texto mascarado ("R$ 1.234,56") em BigDecimal; null se vazio ou fora do limite. */
    public static BigDecimal moedaParaBigDecimal(String texto) {
        String digitos = apenasDigitos(texto);
        if (digitos.isEmpty() || digitos.length() > MAX_DIGITOS_MOEDA) {
            return null;
        }
        return new BigDecimal(new BigInteger(digitos), 2);
    }

    /** CPF com 11 dígitos e dígitos verificadores corretos (aceita máscara). */
    public static boolean cpfValido(String valor) {
        String cpf = apenasDigitos(valor);
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        for (int t = 9; t < 11; t++) {
            int soma = 0;
            for (int i = 0; i < t; i++) {
                soma += (cpf.charAt(i) - '0') * ((t + 1) - i);
            }
            int digito = ((10 * soma) % 11) % 10;
            if (cpf.charAt(t) - '0' != digito) {
                return false;
            }
        }
        return true;
    }

    /** DDD + número: 10 dígitos (fixo) ou 11 dígitos (celular, iniciado por 9); DDD de 11 a 99. */
    public static boolean telefoneValido(String valor) {
        String telefone = apenasDigitos(valor);
        if (telefone.length() != 10 && telefone.length() != 11) {
            return false;
        }
        if (Integer.parseInt(telefone.substring(0, 2)) < 11) {
            return false;
        }
        return telefone.length() == 10 || telefone.charAt(2) == '9';
    }

    public static boolean cepValido(String valor) {
        return apenasDigitos(valor).length() == 8;
    }

    /** Texto em minúsculas e sem acentos, para pesquisas que não diferenciam maiúsculas e acentuação. */
    public static String normalizarBusca(String texto) {
        if (texto == null) {
            return "";
        }
        String decomposto = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return decomposto.replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
