package com.example.att15.model;

import androidx.annotation.NonNull;

/**
 * Usuário (tabela tbUsuario). Os nomes dos campos coincidem com o JSON da API.
 * CPF, telefone e CEP trafegam somente com dígitos.
 */
public class Usuario {
    private int codigo;
    private String nome;
    private int idade;
    private String cpf;
    private String telefone;
    private String cep;

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getIdade() { return idade; }
    public void setIdade(int idade) { this.idade = idade; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }

    @NonNull
    @Override
    public String toString() {
        return "Nome: " + getNome()
                + "\nIdade: " + getIdade()
                + "\nCPF: " + getCpf()
                + "\nTelefone: " + getTelefone()
                + "\nCEP: " + getCep()
                + "\nCódigo: " + getCodigo();
    }
}
