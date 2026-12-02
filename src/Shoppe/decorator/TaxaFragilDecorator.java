package Shoppe.decorator;

import Shoppe.model.Pedido;
import Shoppe.model.Produto;


public class TaxaFragilDecorator extends FreteDecorator {

    private static final Double TAXA_FRAGIL = 8.50;

    public TaxaFragilDecorator(CalculadoraFrete calculadoraEnvolvida) {
        super(calculadoraEnvolvida);
    }

    @Override
    public Double calcular(Pedido pedido) {
        Double valorAtual = super.calcular(pedido);

        boolean possuiFragil = pedido.getProdutos().stream()
                .anyMatch(Produto::isEhFragil);

        return possuiFragil ? valorAtual + TAXA_FRAGIL : valorAtual;
    }
}