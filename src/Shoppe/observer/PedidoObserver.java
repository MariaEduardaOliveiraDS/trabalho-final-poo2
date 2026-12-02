package Shoppe.observer;

import Shoppe.model.Pedido;
import Shoppe.model.StatusEntrega;


@FunctionalInterface
public interface PedidoObserver {
    void onStatusAlterado(Pedido pedido, StatusEntrega statusAnterior, StatusEntrega novoStatus);
}