package com.example.att15;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.att15.util.MascaraTextWatcher;
import com.example.att15.util.Util;

import org.junit.Test;

import java.math.BigDecimal;

/**
 * Testes unitários locais das regras de validação, máscaras e formatação.
 */
public class UtilTest {

    @Test
    public void apenasDigitos_removeFormatacao() {
        assertEquals("52998224725", Util.apenasDigitos("529.982.247-25"));
        assertEquals("", Util.apenasDigitos(null));
        assertEquals("", Util.apenasDigitos("abc"));
    }

    @Test
    public void cpfValido_aceitaCpfCorretoComOuSemMascara() {
        assertTrue(Util.cpfValido("52998224725"));
        assertTrue(Util.cpfValido("529.982.247-25"));
        assertTrue(Util.cpfValido("11144477735"));
        assertTrue(Util.cpfValido("12345678909"));
    }

    @Test
    public void cpfValido_rejeitaCpfIncorreto() {
        assertFalse(Util.cpfValido("52998224726"));   // dígito verificador errado
        assertFalse(Util.cpfValido("11111111111"));   // dígitos repetidos
        assertFalse(Util.cpfValido("1234567890"));    // 10 dígitos
        assertFalse(Util.cpfValido(""));
        assertFalse(Util.cpfValido(null));
    }

    @Test
    public void telefoneValido_regras() {
        assertTrue(Util.telefoneValido("11987654321"));     // celular
        assertTrue(Util.telefoneValido("(11) 98765-4321"));
        assertTrue(Util.telefoneValido("1133445566"));      // fixo
        assertFalse(Util.telefoneValido("11887654321"));    // 11 dígitos sem 9 inicial
        assertFalse(Util.telefoneValido("0987654321"));     // DDD inválido
        assertFalse(Util.telefoneValido("123"));
        assertFalse(Util.telefoneValido(""));
    }

    @Test
    public void cepValido_exige8Digitos() {
        assertTrue(Util.cepValido("01310100"));
        assertTrue(Util.cepValido("01310-100"));
        assertFalse(Util.cepValido("0131010"));
        assertFalse(Util.cepValido(""));
    }

    @Test
    public void formatacaoDeExibicao() {
        assertEquals("529.982.247-25", Util.formatarCpf("52998224725"));
        assertEquals("(11) 98765-4321", Util.formatarTelefone("11987654321"));
        assertEquals("(11) 3344-5566", Util.formatarTelefone("1133445566"));
        assertEquals("01310-100", Util.formatarCep("01310100"));
        // valores fora do padrão são exibidos como estão
        assertEquals("123", Util.formatarCpf("123"));
        assertEquals("", Util.formatarCep(null));
    }

    @Test
    public void formatarMoeda_padraoBrasileiro() {
        assertEquals("R$ 1.234,56", Util.formatarMoeda(new BigDecimal("1234.56")));
        assertEquals("R$ 24,90", Util.formatarMoeda(new BigDecimal("24.9")));
        assertEquals("R$ 0,00", Util.formatarMoeda(BigDecimal.ZERO));
        assertEquals("R$ 99.999.999,99", Util.formatarMoeda(new BigDecimal("99999999.99")));
        assertEquals("", Util.formatarMoeda(null));
    }

    @Test
    public void moedaDigitada_entraPelasCasasDecimais() {
        assertEquals("", Util.formatarMoedaDigitada(""));
        assertEquals("R$ 0,01", Util.formatarMoedaDigitada("1"));
        assertEquals("R$ 0,12", Util.formatarMoedaDigitada("R$ 0,012"));
        assertEquals("R$ 12,34", Util.formatarMoedaDigitada("1234"));
        assertEquals("R$ 1.234,56", Util.formatarMoedaDigitada("R$ 1.234,56"));
        // limite de 10 dígitos (decimal(10,2))
        assertEquals("R$ 99.999.999,99", Util.formatarMoedaDigitada("999999999999"));
    }

    @Test
    public void moedaParaBigDecimal_converteTextoMascarado() {
        assertEquals(new BigDecimal("1234.56"), Util.moedaParaBigDecimal("R$ 1.234,56"));
        assertEquals(new BigDecimal("0.05"), Util.moedaParaBigDecimal("R$ 0,05"));
        assertEquals(0, new BigDecimal("0.00").compareTo(Util.moedaParaBigDecimal("R$ 0,00")));
        assertNull(Util.moedaParaBigDecimal(""));
        assertNull(Util.moedaParaBigDecimal("R$"));
    }

    @Test
    public void mascaraDeDigitacao_cpf() {
        assertEquals("", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, ""));
        assertEquals("123", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, "123"));
        assertEquals("123.4", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, "1234"));
        assertEquals("123.456.789-09", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, "12345678909"));
        assertEquals("123.456.789-09", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, "123456789091234"));
        assertEquals("123", MascaraTextWatcher.formatar(MascaraTextWatcher.CPF, "123.")); // apagou o dígito seguinte
    }

    @Test
    public void mascaraDeDigitacao_telefoneAlternaEntreFixoECelular() {
        assertEquals("(1", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "1"));
        assertEquals("(11", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "11"));
        assertEquals("(11) 9", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "119"));
        assertEquals("(11) 3344-5566", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "1133445566"));
        assertEquals("(11) 98765-4321", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "(11) 9876-54321"));
        assertEquals("(11) 98765-4321", MascaraTextWatcher.formatar(MascaraTextWatcher.TELEFONE, "119876543210"));
    }

    @Test
    public void mascaraDeDigitacao_cep() {
        assertEquals("01310", MascaraTextWatcher.formatar(MascaraTextWatcher.CEP, "01310"));
        assertEquals("01310-1", MascaraTextWatcher.formatar(MascaraTextWatcher.CEP, "013101"));
        assertEquals("01310-100", MascaraTextWatcher.formatar(MascaraTextWatcher.CEP, "013101009"));
    }

    @Test
    public void mascaraDeDigitacao_moedaApagarValorZeradoLimpaOCampo() {
        assertEquals("", MascaraTextWatcher.formatar(MascaraTextWatcher.MOEDA, "R$ 0,0", true));
        assertEquals("R$ 0,00", MascaraTextWatcher.formatar(MascaraTextWatcher.MOEDA, "0", false)); // digitar 0 é permitido
        assertEquals("R$ 0,10", MascaraTextWatcher.formatar(MascaraTextWatcher.MOEDA, "R$ 1,0", true));
    }

    @Test
    public void mascaraDeDigitacao_moeda() {
        assertEquals("R$ 0,05", MascaraTextWatcher.formatar(MascaraTextWatcher.MOEDA, "5"));
        assertEquals("R$ 24,90", MascaraTextWatcher.formatar(MascaraTextWatcher.MOEDA, "R$ 24,90"));
    }

    @Test
    public void normalizarBusca_ignoraMaiusculasEAcentos() {
        assertEquals("jose da silva", Util.normalizarBusca("JOSÉ da Silva"));
        assertEquals("acao", Util.normalizarBusca("  AÇÃO "));
        assertEquals("ergonomica", Util.normalizarBusca("Ergonômica"));
        assertEquals("", Util.normalizarBusca(null));
        assertEquals("", Util.normalizarBusca("   "));
    }
}
