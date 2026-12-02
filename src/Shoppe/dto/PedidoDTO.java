package Shoppe.dto;

import Shoppe.model.StatusEntrega;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PedidoDTO {

  
    public static class ItemResumo {
        private String codigoProduto;
        private String nomeProduto;
        private Double peso;
        private Boolean fragil;

        public ItemResumo(String codigoProduto, String nomeProduto, Double peso, Boolean fragil) {
            this.codigoProduto = codigoProduto;
            this.nomeProduto = nomeProduto;
            this.peso = peso;
            this.fragil = fragil;
        }

        public String getCodigoProduto() { return codigoProduto; }
        public String getNomeProduto() { return nomeProduto; }
        public Double getPeso() { return peso; }
        public Boolean getFragil() { return fragil; }

        @Override
        public String toString() {
            return String.format("%s - %s (%.2fkg%s)",
                    codigoProduto, nomeProduto, peso, Boolean.TRUE.equals(fragil) ? " - FRAGIL" : "");
        }
    }

    private String idPedido;
    private String clienteCpf;
    private String clienteNome;
    private StatusEntrega status;
    private Date dataSaida;
    private Double valorFrete; // Wrapper class
    private Double pesoTotal;  // Wrapper class
    private List<ItemResumo> itens;

    public PedidoDTO() {
        this.itens = new ArrayList<>();
        this.valorFrete = 0.0;
        this.pesoTotal = 0.0;
    }

    public PedidoDTO(String idPedido, String clienteCpf, String clienteNome, StatusEntrega status,
                     Date dataSaida, Double valorFrete, Double pesoTotal, List<ItemResumo> itens) {
        this.idPedido = idPedido;
        this.clienteCpf = clienteCpf;
        this.clienteNome = clienteNome;
        this.status = status;
        this.dataSaida = dataSaida;
        this.valorFrete = (valorFrete != null) ? valorFrete : 0.0;
        this.pesoTotal = (pesoTotal != null) ? pesoTotal : 0.0;
        this.itens = (itens != null) ? itens : new ArrayList<>();
    }

    public String getIdPedido() { return idPedido; }
    public void setIdPedido(String idPedido) { this.idPedido = idPedido; }

    public String getClienteCpf() { return clienteCpf; }
    public void setClienteCpf(String clienteCpf) { this.clienteCpf = clienteCpf; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public StatusEntrega getStatus() { return status; }
    public void setStatus(StatusEntrega status) { this.status = status; }

    public Date getDataSaida() { return dataSaida; }
    public void setDataSaida(Date dataSaida) { this.dataSaida = dataSaida; }

    public Double getValorFrete() { return valorFrete; }
    public void setValorFrete(Double valorFrete) { this.valorFrete = valorFrete; }

    public Double getPesoTotal() { return pesoTotal; }
    public void setPesoTotal(Double pesoTotal) { this.pesoTotal = pesoTotal; }

    public List<ItemResumo> getItens() { return itens; }
    public void setItens(List<ItemResumo> itens) { this.itens = itens; }

    @Override
    public String toString() {
        return String.format("Pedido [%s] | Cliente: %s (%s) | Status: %s | Itens: %d | Peso Total: %.2fkg | Frete: R$ %.2f",
                idPedido, clienteNome, clienteCpf, status, itens.size(), pesoTotal, valorFrete);
    }
}