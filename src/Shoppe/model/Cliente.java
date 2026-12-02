package Shoppe.model;

import java.util.Objects;

/**
 * Classe que representa um Cliente no sistema.
 */
public class Cliente {
    private String cpf; // O CPF será usado como ID do cliente
    private String nome;
    private String endereco;

    public Cliente(String cpf, String nome, String endereco) {
        this.setCpf(cpf);
        this.setNome(nome);
        this.setEndereco(endereco);
    }

    // Getters e Setters com validação
    public String getCpf() { 
        return cpf; 
    }

    public void setCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("O CPF do cliente nao pode ser vazio!");
        }
        this.cpf = cpf.trim();
    }

    public String getNome() { 
        return nome; 
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do cliente nao pode ser vazio!");
        }
        this.nome = nome.trim();
    }

    public String getEndereco() { 
        return endereco; 
    }

    public void setEndereco(String endereco) {
        if (endereco == null || endereco.trim().isEmpty()) {
            throw new IllegalArgumentException("O endereco do cliente nao pode ser vazio!");
        }
        this.endereco = endereco.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cliente outro = (Cliente) obj;
        return Objects.equals(this.cpf, outro.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return "Cliente: " + nome + " | CPF: " + cpf + " | Endereco: " + endereco;
    }
}