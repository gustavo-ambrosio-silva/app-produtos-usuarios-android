package com.example.att15.util;

import android.text.Editable;
import android.text.Selection;
import android.text.TextWatcher;
import android.widget.EditText;

import java.math.BigDecimal;

/**
 * Aplica máscara de digitação em um EditText: CPF, telefone, CEP ou valor monetário.
 * Uso: MascaraTextWatcher.aplicar(edtCpf, MascaraTextWatcher.CPF);
 * O android:maxLength do campo deve ser igual ao tamanho do texto mascarado.
 */
public class MascaraTextWatcher implements TextWatcher {

    public static final int CPF = 1;
    public static final int TELEFONE = 2;
    public static final int CEP = 3;
    public static final int MOEDA = 4;

    private final int tipo;
    private boolean atualizando = false;
    private boolean apagando = false;

    public MascaraTextWatcher(int tipo) {
        this.tipo = tipo;
    }

    public static void aplicar(EditText campo, int tipo) {
        campo.addTextChangedListener(new MascaraTextWatcher(tipo));
    }

    /** Texto formatado para o conteúdo digitado (testável sem o Android). */
    public static String formatar(int tipo, String texto) {
        String digitos = Util.apenasDigitos(texto);
        switch (tipo) {
            case CPF:
                return Util.aplicarMascara(limitar(digitos, 11), Util.MASCARA_CPF);
            case TELEFONE:
                digitos = limitar(digitos, 11);
                return Util.aplicarMascara(digitos, Util.mascaraTelefone(digitos));
            case CEP:
                return Util.aplicarMascara(limitar(digitos, 8), Util.MASCARA_CEP);
            case MOEDA:
                return Util.formatarMoedaDigitada(texto);
            default:
                return texto;
        }
    }

    /**
     * Como {@link #formatar(int, String)}, mas, ao APAGAR um valor monetário que ficou zerado,
     * esvazia o campo (sem isso o backspace pararia em "R$ 0,00" e o campo nunca seria limpo).
     */
    public static String formatar(int tipo, String texto, boolean apagando) {
        if (tipo == MOEDA && apagando) {
            BigDecimal valor = Util.moedaParaBigDecimal(texto);
            if (valor != null && valor.signum() == 0) {
                return "";
            }
        }
        return formatar(tipo, texto);
    }

    private static String limitar(String digitos, int maximo) {
        return digitos.length() > maximo ? digitos.substring(0, maximo) : digitos;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        if (!atualizando) {
            apagando = after < count;
        }
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (atualizando) {
            return;
        }
        String atual = s.toString();
        String formatado = formatar(tipo, atual, apagando);
        if (!formatado.equals(atual)) {
            atualizando = true;
            s.replace(0, s.length(), formatado);
            Selection.setSelection(s, s.length());
            atualizando = false;
        }
    }
}
