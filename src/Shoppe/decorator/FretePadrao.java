package Shoppe.decorator;

import Shoppe.model.Pedido;


public class FretePadrao implements CalculadoraFrete {

    private static final Double TARIFA_BASE = 10.00;

    @Override
    public Double calcular(Pedido pedido) {
        return TARIFA_BASE;
    }
}