package Shoppe.controller;

import Shoppe.dao.IDAO;
import Shoppe.dto.ClienteDTO;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.mapper.ClienteMapper;
import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ClienteController {

    private final IDAO<Cliente, String> clienteDao;
    private final IDAO<Pedido, String> pedidoDao;
    private final ClienteMapper mapper;

    public ClienteController(IDAO<Cliente, String> clienteDao, IDAO<Pedido, String> pedidoDao) {
        this.clienteDao = clienteDao;
        this.pedidoDao = pedidoDao;
        this.mapper = new ClienteMapper();
    }

    // Create
    public void cadastrarCliente(String cpf, String nome, String endereco) throws RegraNegocioException {
        Cliente novoCliente = new Cliente(cpf, nome, endereco);
        clienteDao.salvar(novoCliente);
    }

    // Read (todos): converte para DTO e preenche a quantidade de pedidos via Stream + Lambda
    public List<ClienteDTO> listarClientes() {
        List<Pedido> todosPedidos = pedidoDao.listarTodos();

        return clienteDao.listarTodos().stream()
                .sorted(Comparator.comparing(Cliente::getNome))
                .map(cliente -> {
                    ClienteDTO dto = mapper.toDTO(cliente);
                    int qtdPedidos = (int) todosPedidos.stream()
                            .filter(p -> p.getCliente().equals(cliente))
                            .count();
                    dto.setTotalPedidos(qtdPedidos);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // Read (por CPF)
    public ClienteDTO buscarCliente(String cpf) throws EntidadeNaoEncontradaException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um CPF valido para busca!");
        }
        Cliente cliente = clienteDao.buscarPorId(cpf.trim());
        ClienteDTO dto = mapper.toDTO(cliente);

        int qtdPedidos = (int) pedidoDao.listarTodos().stream()
                .filter(p -> p.getCliente().equals(cliente))
                .count();
        dto.setTotalPedidos(qtdPedidos);

        return dto;
    }

    // Consulta funcional usando Predicate + Stream + Lambda
    public List<ClienteDTO> filtrarClientes(Predicate<Cliente> criterio) {
        return clienteDao.listarTodos().stream()
                .filter(criterio)
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // Update
    public void atualizarCliente(String cpf, String novoNome, String novoEndereco) throws EntidadeNaoEncontradaException {
        Cliente cliente = clienteDao.buscarPorId(cpf.trim());
        cliente.setNome(novoNome);
        cliente.setEndereco(novoEndereco);
        clienteDao.atualizar(cliente);
    }

    // Delete
    public void removerCliente(String cpf) throws EntidadeNaoEncontradaException, RegraNegocioException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um CPF valido para remocao!");
        }
        clienteDao.deletar(cpf.trim());
    }
}