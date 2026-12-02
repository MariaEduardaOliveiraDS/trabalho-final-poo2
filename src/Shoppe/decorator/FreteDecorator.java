package Shoppe.decorator;

import Shoppe.model.Pedido;


public abstract class FreteDecorator implements CalculadoraFrete {

    protected CalculadoraFrete calculadoraEnvolvida;

    public FreteDecorator(CalculadoraFrete calculadoraEnvolvida) {
        this.calculadoraEnvolvida = calculadoraEnvolvida;
    }

    @Override
    public Double calcular(Pedido pedido) {
        return calculadoraEnvolvida.calcular(pedido);
    }
}