package Shoppe.decorator;

import Shoppe.model.Pedido;


public interface CalculadoraFrete {
    Double calcular(Pedido pedido);
}