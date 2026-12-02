package Shoppe.model;

import java.util.Objects;

// Essa classe é o molde para criar os produtos que ficam no estoque da nossa loja.
public class Produto {
    private String codigo; // O código do produto vai ser usado como ID
    private String nome;
    private double peso;
    private String dimensoes;
    private String empresaResponsavel; // Empresa que vende ou entrega o produto
    private boolean ehFragil; // Marca verdadeiro se quebrar fácil, falso se for tranquilo de transportar

    // Construtor chamando os setters para validar todos os dados na criação
    public Produto(String codigo, String nome, double peso, String dimensoes, String empresaResponsavel, boolean ehFragil) {
        this.setCodigo(codigo);
        this.setNome(nome);
        this.setPeso(peso);
        this.setDimensoes(dimensoes);
        this.setEmpresaResponsavel(empresaResponsavel);
        this.setEhFragil(ehFragil);
    }

    // Getters e Setters com validação
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("O codigo do produto nao pode ser vazio!");
        }
        this.codigo = codigo.trim();
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto nao pode ser vazio!");
        }
        this.nome = nome.trim();
    }

    public double getPeso() { return peso; }
    public void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("O peso do produto deve ser maior que zero!");
        }
        this.peso = peso;
    }

    public String getDimensoes() { return dimensoes; }
    public void setDimensoes(String dimensoes) {
        if (dimensoes == null || dimensoes.trim().isEmpty()) {
            throw new IllegalArgumentException("As dimensoes do produto nao podem ser vazias!");
        }
        this.dimensoes = dimensoes.trim();
    }

    public String getEmpresaResponsavel() { return empresaResponsavel; }
    public void setEmpresaResponsavel(String empresaResponsavel) {
        if (empresaResponsavel == null || empresaResponsavel.trim().isEmpty()) {
            throw new IllegalArgumentException("A empresa responsavel nao pode ser vazia!");
        }
        this.empresaResponsavel = empresaResponsavel.trim();
    }

    public boolean isEhFragil() { return ehFragil; }
    public void setEhFragil(boolean ehFragil) { this.ehFragil = ehFragil; }

    // Compara dois produtos logicamente pelo código
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Produto outro = (Produto) obj;
        return Objects.equals(this.codigo, outro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    // Formata o produto para aparecer bonitinho no terminal em vez de um código de memória estranho
    @Override
    public String toString() {
        // Truquezinho legal aqui (operador ternário): se ehFragil for true, a variável guarda "SIM", senão guarda "NÃO"
        // pra nao precisar o if/else
        String fragilTexto = ehFragil ? "SIM" : "NAO";
        
        return "Prod [" + codigo + "] " + nome + " | Peso: " + peso + "kg | Dimensoes: " + dimensoes + " | Fragil: " + fragilTexto + " | Empresa: " + empresaResponsavel;
    }
}