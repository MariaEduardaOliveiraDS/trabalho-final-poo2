package Shoppe.mapper;

import Shoppe.dto.PedidoDTO;
import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import java.util.List;
import java.util.stream.Collectors;

public class PedidoMapper implements Mapper<Pedido, PedidoDTO> {

    @Override
    public PedidoDTO toDTO(Pedido entidade) {
        if (entidade == null) return null;

        // Converte List<Produto> em List<PedidoDTO.ItemResumo> usando Stream + Lambda
        List<PedidoDTO.ItemResumo> itensResumo = entidade.getProdutos().stream()
                .map(p -> new PedidoDTO.ItemResumo(
                        p.getCodigo(),
                        p.getNome(),
                        p.getPeso(),
                        p.isEhFragil()
                ))
                .collect(Collectors.toList());

        return new PedidoDTO(
                entidade.getIdPedido(),
                entidade.getCliente().getCpf(),
                entidade.getCliente().getNome(),
                entidade.getStatus(),
                entidade.getDataSaida(),
                entidade.getValorFrete(),
                entidade.calcularPesoTotal(),
                itensResumo
        );
    }

    @Override
    public Pedido toEntity(PedidoDTO dto) {
        if (dto == null) return null;
        Cliente cliente = new Cliente(dto.getClienteCpf(), dto.getClienteNome(), "Endereco cadastrado no banco");
        Pedido pedido = new Pedido(dto.getIdPedido(), cliente);
        if (dto.getStatus() != null) {
            pedido.setStatus(dto.getStatus());
        }
        if (dto.getDataSaida() != null) {
            pedido.setDataSaida(dto.getDataSaida());
        }
        pedido.setValorFrete(dto.getValorFrete());
        return pedido;
    }
}