package Shoppe.observer;

import Shoppe.model.Pedido;
import Shoppe.model.StatusEntrega;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class LogAuditoriaObserver implements PedidoObserver {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void onStatusAlterado(Pedido pedido, StatusEntrega statusAnterior, StatusEntrega novoStatus) {
        String agora = LocalDateTime.now().format(FORMATTER);
        System.out.println("[LOG AUDITORIA - " + agora + "] Pedido " + pedido.getIdPedido()
                + " | Transicao: " + statusAnterior + " -> " + novoStatus);
    }
}