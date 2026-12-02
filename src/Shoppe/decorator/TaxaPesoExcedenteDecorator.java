package Shoppe.decorator;

import Shoppe.model.Pedido;
import Shoppe.model.Produto;


public class TaxaPesoExcedenteDecorator extends FreteDecorator {

    private static final Double LIMITE_PESO_KG = 2.0;
    private static final Double VALOR_POR_KG_EXTRA = 5.00;

    public TaxaPesoExcedenteDecorator(CalculadoraFrete calculadoraEnvolvida) {
        super(calculadoraEnvolvida);
    }

    @Override
    public Double calcular(Pedido pedido) {
        Double valorAtual = super.calcular(pedido);

        double pesoTotal = pedido.getProdutos().stream()
                .mapToDouble(Produto::getPeso)
                .sum();

        if (pesoTotal > LIMITE_PESO_KG) {
            double excedente = pesoTotal - LIMITE_PESO_KG;
            return valorAtual + (excedente * VALOR_POR_KG_EXTRA);
        }
        return valorAtual;
    }
}