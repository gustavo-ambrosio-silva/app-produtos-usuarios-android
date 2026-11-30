package com.example.att15.model;

import androidx.annotation.NonNull;

import java.math.BigDecimal;

/**
 * Produto (tabela tbProduto). Os nomes dos campos coincidem com o JSON da API.
 * O valor monetário usa BigDecimal para evitar erros de arredondamento.
 */
public class Produto {
    private int codigo;
    private String nome;
    private String descricao;
    private BigDecimal valor;
    private String tipo;
    private String setor;

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }

    @NonNull
    @Override
    public String toString() {
        return "Nome: " + getNome()
                + "\nDescrição: " + getDescricao()
                + "\nValor: " + getValor()
                + "\nTipo: " + getTipo()
                + "\nSetor: " + getSetor()
                + "\nCódigo: " + getCodigo();
    }
}
