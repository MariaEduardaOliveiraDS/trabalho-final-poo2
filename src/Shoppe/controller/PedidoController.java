package Shoppe.controller;

import Shoppe.dao.IDAO;
import Shoppe.decorator.CalculadoraFrete;
import Shoppe.decorator.FretePadrao;
import Shoppe.decorator.TaxaFragilDecorator;
import Shoppe.decorator.TaxaPesoExcedenteDecorator;
import Shoppe.dto.PedidoDTO;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.mapper.PedidoMapper;
import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import Shoppe.model.Produto;
import Shoppe.model.StatusEntrega;
import Shoppe.observer.LogAuditoriaObserver;
import Shoppe.observer.NotificacaoClienteObserver;
import Shoppe.observer.PedidoObserver;
import java.util.List;
import java.util.stream.Collectors;

public class PedidoController {

    private final IDAO<Pedido, String> pedidoDao;
    private final IDAO<Cliente, String> clienteDao;
    private final IDAO<Produto, String> produtoDao;
    private final PedidoMapper mapper;
    private final CalculadoraFrete calculadoraFrete;

    public PedidoController(IDAO<Pedido, String> pedidoDao, IDAO<Cliente, String> clienteDao, IDAO<Produto, String> produtoDao) {
        this.pedidoDao = pedidoDao;
        this.clienteDao = clienteDao;
        this.produtoDao = produtoDao;
        this.mapper = new PedidoMapper();

        // PADRAO ESTRUTURAL (DECORATOR): empilha FretePadrao + TaxaFragil + TaxaPesoExcedente
        this.calculadoraFrete = new TaxaPesoExcedenteDecorator(
                new TaxaFragilDecorator(
                        new FretePadrao()
                )
        );
    }

    // Create: cria o pedido, calcula o frete inicial via Decorator e persiste no banco
    public PedidoDTO criarPedido(String idPedido, String cpfCliente) throws EntidadeNaoEncontradaException, RegraNegocioException {
        Cliente cliente = clienteDao.buscarPorId(cpfCliente.trim());
        Pedido novoPedido = new Pedido(idPedido, cliente);
        novoPedido.setValorFrete(calculadoraFrete.calcular(novoPedido));
        pedidoDao.salvar(novoPedido);
        return mapper.toDTO(novoPedido);
    }

    // Adiciona produto ao pedido, recalcula o frete (Decorator) e atualiza no PostgreSQL
    public PedidoDTO adicionarProdutoAoPedido(String idPedido, String codigoProduto) throws EntidadeNaoEncontradaException, RegraNegocioException {
        Pedido pedido = pedidoDao.buscarPorId(idPedido.trim());

        if (pedido.getStatus() == StatusEntrega.ENTREGUE) {
            throw new RegraNegocioException("Nao e possivel adicionar produtos a um pedido ja ENTREGUE!");
        }

        Produto produto = produtoDao.buscarPorId(codigoProduto.trim());
        pedido.adicionarProduto(produto);

        // Recalcula o frete dinamicamente considerando fragilidade e peso total
        Double novoFrete = calculadoraFrete.calcular(pedido);
        pedido.setValorFrete(novoFrete);

        pedidoDao.atualizar(pedido);
        return mapper.toDTO(pedido);
    }

    // Update: altera status e dispara o padrao OBSERVER automaticamente
    public void atualizarStatusPedido(String idPedido, StatusEntrega novoStatus) throws EntidadeNaoEncontradaException {
        Pedido pedido = pedidoDao.buscarPorId(idPedido.trim());

        // Inscreve os observadores concretos
        pedido.adicionarObservador(new NotificacaoClienteObserver());
        pedido.adicionarObservador(new LogAuditoriaObserver());

        // Exemplo de CLASSE INTERNA ANONIMA (Anonymous Inner Class) implementando PedidoObserver
        pedido.adicionarObservador(new PedidoObserver() {
            @Override
            public void onStatusAlterado(Pedido p, StatusEntrega anterior, StatusEntrega atual) {
                if (atual == StatusEntrega.ENTREGUE) {
                    System.out.println("[SISTEMA] Pedido " + p.getIdPedido() + " finalizado com sucesso!");
                }
            }
        });

        // Dispara todos os observadores e salva no PostgreSQL
        pedido.setStatus(novoStatus);
        pedidoDao.atualizar(pedido);
    }

    // Read (todos)
    public List<PedidoDTO> listarPedidos() {
        return pedidoDao.listarTodos().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // Read (por ID)
    public PedidoDTO buscarPedido(String idPedido) throws EntidadeNaoEncontradaException {
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um ID de pedido valido!");
        }
        return mapper.toDTO(pedidoDao.buscarPorId(idPedido.trim()));
    }

    // Stream + Lambda: filtra pedidos por status
    public List<PedidoDTO> listarPedidosPorStatus(StatusEntrega status) {
        return pedidoDao.listarTodos().stream()
                .filter(p -> p.getStatus() == status)
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // Stream + Lambda: soma o faturamento total de fretes cadastrados
    public Double calcularFaturamentoTotalFrete() {
        return pedidoDao.listarTodos().stream()
                .mapToDouble(Pedido::getValorFrete)
                .sum();
    }

    // Delete
    public void removerPedido(String idPedido) throws EntidadeNaoEncontradaException, RegraNegocioException {
        if (idPedido == null || idPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um ID valido para remocao!");
        }
        pedidoDao.deletar(idPedido.trim());
    }
}