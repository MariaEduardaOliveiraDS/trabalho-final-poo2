package Shoppe.dao;

import Shoppe.db.ConexaoDB;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.PersistenciaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import Shoppe.model.Produto;
import Shoppe.model.StatusEntrega;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PedidoDAO implements IDAO<Pedido, String> {

    @Override
    public void salvar(Pedido pedido) throws RegraNegocioException {
        if (pedido == null) {
            throw new RegraNegocioException("Pedido nao pode ser nulo!");
        }
        String sqlPedido = "INSERT INTO pedidos (id_pedido, cliente_cpf, status, data_saida, valor_frete) VALUES (?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO pedido_produtos (id_pedido, codigo_produto) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = ConexaoDB.getInstancia().getConexao();
            conn.setAutoCommit(false); // Inicia transacao atomica

            try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedido)) {
                stmtPed.setString(1, pedido.getIdPedido());
                stmtPed.setString(2, pedido.getCliente().getCpf());
                stmtPed.setString(3, pedido.getStatus().name());
                stmtPed.setTimestamp(4, new Timestamp(pedido.getDataSaida().getTime()));
                stmtPed.setDouble(5, pedido.getValorFrete());
                stmtPed.executeUpdate();
            }

            try (PreparedStatement stmtItem = conn.prepareStatement(sqlItem)) {
                for (Produto prod : pedido.getProdutos()) {
                    stmtItem.setString(1, pedido.getIdPedido());
                    stmtItem.setString(2, prod.getCodigo());
                    stmtItem.addBatch();
                }
                stmtItem.executeBatch();
            }

            conn.commit(); // Confirma gravacao nas duas tabelas
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            if ("23505".equals(e.getSQLState())) {
                throw new RegraNegocioException("Ja existe um pedido cadastrado com o ID: " + pedido.getIdPedido());
            }
            throw new PersistenciaException("Erro ao salvar pedido no PostgreSQL: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public List<Pedido> listarTodos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.id_pedido, p.status, p.data_saida, p.valor_frete, " +
                     "c.cpf, c.nome, c.endereco " +
                     "FROM pedidos p " +
                     "INNER JOIN clientes c ON p.cliente_cpf = c.cpf " +
                     "ORDER BY p.data_saida DESC";

        try {
            Connection conn = ConexaoDB.getInstancia().getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Pedido pedido = mapearPedidoBase(rs);
                    carregarItensDoPedido(conn, pedido);
                    lista.add(pedido);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pedidos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Pedido buscarPorId(String idPedido) throws EntidadeNaoEncontradaException {
        String sql = "SELECT p.id_pedido, p.status, p.data_saida, p.valor_frete, " +
                     "c.cpf, c.nome, c.endereco " +
                     "FROM pedidos p " +
                     "INNER JOIN clientes c ON p.cliente_cpf = c.cpf " +
                     "WHERE p.id_pedido = ?";

        try {
            Connection conn = ConexaoDB.getInstancia().getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, idPedido);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Pedido pedido = mapearPedidoBase(rs);
                        carregarItensDoPedido(conn, pedido);
                        return pedido;
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pedido: " + e.getMessage(), e);
        }
        throw new EntidadeNaoEncontradaException("Pedido com ID '" + idPedido + "' nao encontrado no banco!");
    }

    @Override
    public void atualizar(Pedido pedido) throws EntidadeNaoEncontradaException {
        if (pedido == null) {
            throw new EntidadeNaoEncontradaException("Pedido invalido para atualizacao!");
        }
        String sqlUpdate = "UPDATE pedidos SET cliente_cpf = ?, status = ?, valor_frete = ? WHERE id_pedido = ?";
        String sqlDeleteItens = "DELETE FROM pedido_produtos WHERE id_pedido = ?";
        String sqlInsertItem = "INSERT INTO pedido_produtos (id_pedido, codigo_produto) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = ConexaoDB.getInstancia().getConexao();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                stmt.setString(1, pedido.getCliente().getCpf());
                stmt.setString(2, pedido.getStatus().name());
                stmt.setDouble(3, pedido.getValorFrete());
                stmt.setString(4, pedido.getIdPedido());

                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    conn.rollback();
                    throw new EntidadeNaoEncontradaException("Pedido '" + pedido.getIdPedido() + "' nao encontrado para atualizacao!");
                }
            }

            // Sincroniza os itens do pedido na tabela associativa
            try (PreparedStatement stmtDel = conn.prepareStatement(sqlDeleteItens)) {
                stmtDel.setString(1, pedido.getIdPedido());
                stmtDel.executeUpdate();
            }

            try (PreparedStatement stmtIns = conn.prepareStatement(sqlInsertItem)) {
                for (Produto prod : pedido.getProdutos()) {
                    stmtIns.setString(1, pedido.getIdPedido());
                    stmtIns.setString(2, prod.getCodigo());
                    stmtIns.addBatch();
                }
                stmtIns.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Erro ao atualizar pedido: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void deletar(String idPedido) throws EntidadeNaoEncontradaException {
        String sql = "DELETE FROM pedidos WHERE id_pedido = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, idPedido);
            int linhas = stmt.executeUpdate();
            if (linhas == 0) {
                throw new EntidadeNaoEncontradaException("Pedido com ID '" + idPedido + "' nao encontrado para remocao!");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao deletar pedido: " + e.getMessage(), e);
        }
    }

    private Pedido mapearPedidoBase(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cpf"),
                rs.getString("nome"),
                rs.getString("endereco")
        );
        Pedido pedido = new Pedido(rs.getString("id_pedido"), cliente);
        pedido.setStatus(StatusEntrega.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("data_saida");
        if (ts != null) {
            pedido.setDataSaida(new Date(ts.getTime()));
        }
        pedido.setValorFrete(rs.getDouble("valor_frete"));
        return pedido;
    }

    private void carregarItensDoPedido(Connection conn, Pedido pedido) throws SQLException {
        String sqlItens = "SELECT pr.codigo, pr.nome, pr.peso, pr.dimensoes, pr.empresa_responsavel, pr.eh_fragil " +
                          "FROM produtos pr " +
                          "INNER JOIN pedido_produtos pp ON pr.codigo = pp.codigo_produto " +
                          "WHERE pp.id_pedido = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sqlItens)) {
            stmt.setString(1, pedido.getIdPedido());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Produto produto = new Produto(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getDouble("peso"),
                            rs.getString("dimensoes"),
                            rs.getString("empresa_responsavel"),
                            rs.getBoolean("eh_fragil")
                    );
                    pedido.adicionarProduto(produto);
                }
            }
        }
    }
}