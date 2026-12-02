package Shoppe.model;

import Shoppe.observer.PedidoObserver;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class Pedido {
    private String idPedido;
    private Cliente cliente;
    private List<Produto> produtos;
    private StatusEntrega status;
    private Date dataSaida;
    private Double valorFrete; // Wrapper class sincronizada com o banco
    private List<PedidoObserver> observadores; // Lista do padrao Observer

    public Pedido(String idPedido, Cliente cliente) {
        this.setIdPedido(idPedido);
        this.setCliente(cliente);
        this.produtos = new ArrayList<>();
        this.observadores = new ArrayList<>();
        this.valorFrete = 0.0;
        this.setStatus(StatusEntrega.PENDENTE);
        this.dataSaida = new Date();
    }

    // Metodos do padrao Observer
    public void adicionarObservador(PedidoObserver observer) {
        if (observer != null && !this.observadores.contains(observer)) {
            this.observadores.add(observer);
        }
    }

    public void removerObservador(PedidoObserver observer) {
        this.observadores.remove(observer);
    }

    private void notificarObservadores(StatusEntrega anterior, StatusEntrega novo) {
        for (PedidoObserver obs : observadores) {
            obs.onStatusAlterado(this, anterior, novo);
        }
    }

    public void adicionarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Nao e possivel adicionar um produto nulo ao pedido!");
        }
        this.produtos.add(produto);
    }

    // Calcula o peso total dos itens do pedido usando Stream + Lambda
    public Double calcularPesoTotal() {
        return produtos.stream()
                .mapToDouble(Produto::getPeso)
                .sum();
    }

    // Getters e Setters
    public String getIdPedido() { return idPedido; }
    public void setIdPedido(String idPedido) {
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID do pedido nao pode ser vazio!");
        }
        this.idPedido = idPedido.trim();
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("O pedido precisa estar associado a um cliente valido!");
        }
        this.cliente = cliente;
    }

    public List<Produto> getProdutos() { return produtos; }

    public StatusEntrega getStatus() { return status; }
    public void setStatus(StatusEntrega novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("O status da entrega nao pode ser nulo!");
        }
        StatusEntrega anterior = this.status;
        this.status = novoStatus;

        // Dispara os observadores somente quando ha uma mudanca real de status
        if (anterior != null && anterior != novoStatus) {
            notificarObservadores(anterior, novoStatus);
        }
    }

    public Date getDataSaida() { return dataSaida; }
    public void setDataSaida(Date dataSaida) {
        if (dataSaida != null) {
            this.dataSaida = dataSaida;
        }
    }

    public Double getValorFrete() { return valorFrete; }
    public void setValorFrete(Double valorFrete) {
        this.valorFrete = (valorFrete != null && valorFrete >= 0) ? valorFrete : 0.0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Pedido outro = (Pedido) obj;
        return Objects.equals(this.idPedido, outro.idPedido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPedido);
    }

    @Override
    public String toString() {
        return String.format("Pedido: %s | Status: %s | Cliente: %s | Itens: %d | Frete: R$ %.2f",
                idPedido, status, cliente.getNome(), produtos.size(), valorFrete);
    }
}