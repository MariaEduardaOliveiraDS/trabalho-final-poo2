package Shoppe.dao;

import Shoppe.db.ConexaoDB;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.PersistenciaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements IDAO<Cliente, String> {

    @Override
    public void salvar(Cliente cliente) throws RegraNegocioException {
        if (cliente == null) {
            throw new RegraNegocioException("Cliente nao pode ser nulo!");
        }
        String sql = "INSERT INTO clientes (cpf, nome, endereco) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, cliente.getCpf());
            stmt.setString(2, cliente.getNome());
            stmt.setString(3, cliente.getEndereco());
            stmt.executeUpdate();
        } catch (SQLException e) {
            // Codigo SQLState 23505 no PostgreSQL = violacao de chave unica (CPF ja existe)
            if ("23505".equals(e.getSQLState())) {
                throw new RegraNegocioException("Ja existe um cliente cadastrado no banco com o CPF: " + cliente.getCpf());
            }
            throw new PersistenciaException("Erro ao salvar cliente no PostgreSQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT cpf, nome, endereco FROM clientes ORDER BY nome";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Cliente buscarPorId(String cpf) throws EntidadeNaoEncontradaException {
        String sql = "SELECT cpf, nome, endereco FROM clientes WHERE cpf = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cliente por CPF: " + e.getMessage(), e);
        }
        throw new EntidadeNaoEncontradaException("Cliente com CPF '" + cpf + "' nao encontrado no banco!");
    }

    @Override
    public void atualizar(Cliente cliente) throws EntidadeNaoEncontradaException {
        if (cliente == null) {
            throw new EntidadeNaoEncontradaException("Cliente invalido para atualizacao!");
        }
        String sql = "UPDATE clientes SET nome = ?, endereco = ? WHERE cpf = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEndereco());
            stmt.setString(3, cliente.getCpf());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new EntidadeNaoEncontradaException("Nao foi possivel atualizar: CPF '" + cliente.getCpf() + "' nao encontrado!");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(String cpf) throws EntidadeNaoEncontradaException, RegraNegocioException {
        String sql = "DELETE FROM clientes WHERE cpf = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, cpf);
            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new EntidadeNaoEncontradaException("Cliente com CPF '" + cpf + "' nao encontrado para remocao!");
            }
        } catch (SQLException e) {
            // Codigo 23503 = violacao de chave estrangeira (cliente ainda possui pedidos)
            if ("23503".equals(e.getSQLState())) {
                throw new RegraNegocioException("Nao e possivel remover este cliente pois ele possui pedidos vinculados!");
            }
            throw new PersistenciaException("Erro ao deletar cliente: " + e.getMessage(), e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("cpf"),
                rs.getString("nome"),
                rs.getString("endereco")
        );
    }
}