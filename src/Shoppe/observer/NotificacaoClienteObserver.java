package Shoppe.observer;

import Shoppe.model.Pedido;
import Shoppe.model.StatusEntrega;


public class NotificacaoClienteObserver implements PedidoObserver {

    @Override
    public void onStatusAlterado(Pedido pedido, StatusEntrega statusAnterior, StatusEntrega novoStatus) {
        System.out.println("[NOTIFICACAO CLIENTE] Ola, " + pedido.getCliente().getNome()
                + "! Seu pedido " + pedido.getIdPedido()
                + " mudou de [" + statusAnterior + "] para [" + novoStatus + "].");
    }
}