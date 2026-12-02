package Shoppe.dto;

public class ClienteDTO {
    private String cpf;
    private String nome;
    private String endereco;
    private Integer totalPedidos; 

    public ClienteDTO() {
        this.totalPedidos = 0;
    }

    public ClienteDTO(String cpf, String nome, String endereco, Integer totalPedidos) {
        this.cpf = cpf;
        this.nome = nome;
        this.endereco = endereco;
        this.totalPedidos = (totalPedidos != null) ? totalPedidos : 0;
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public Integer getTotalPedidos() { return totalPedidos; }
    public void setTotalPedidos(Integer totalPedidos) { this.totalPedidos = totalPedidos; }

    @Override
    public String toString() {
        return "ClienteDTO [" + cpf + "] " + nome + " | Endereco: " + endereco + " | Pedidos: " + totalPedidos;
    }
}