package Shoppe.dao;

import Shoppe.db.ConexaoDB;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.PersistenciaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.model.Produto;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO implements IDAO<Produto, String> {

    @Override
    public void salvar(Produto produto) throws RegraNegocioException {
        if (produto == null) {
            throw new RegraNegocioException("Produto nao pode ser nulo!");
        }
        String sql = "INSERT INTO produtos (codigo, nome, peso, dimensoes, empresa_responsavel, eh_fragil) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, produto.getCodigo());
            stmt.setString(2, produto.getNome());
            stmt.setDouble(3, produto.getPeso());
            stmt.setString(4, produto.getDimensoes());
            stmt.setString(5, produto.getEmpresaResponsavel());
            stmt.setBoolean(6, produto.isEhFragil());
            stmt.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RegraNegocioException("Ja existe um produto cadastrado com o codigo: " + produto.getCodigo());
            }
            throw new PersistenciaException("Erro ao salvar produto no PostgreSQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT codigo, nome, peso, dimensoes, empresa_responsavel, eh_fragil FROM produtos ORDER BY nome";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProduto(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Produto buscarPorId(String codigo) throws EntidadeNaoEncontradaException {
        String sql = "SELECT codigo, nome, peso, dimensoes, empresa_responsavel, eh_fragil FROM produtos WHERE codigo = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, codigo);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearProduto(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto: " + e.getMessage(), e);
        }
        throw new EntidadeNaoEncontradaException("Produto com codigo '" + codigo + "' nao encontrado no banco!");
    }

    @Override
    public void atualizar(Produto produto) throws EntidadeNaoEncontradaException {
        if (produto == null) {
            throw new EntidadeNaoEncontradaException("Produto invalido para atualizacao!");
        }
        String sql = "UPDATE produtos SET nome = ?, peso = ?, dimensoes = ?, empresa_responsavel = ?, eh_fragil = ? WHERE codigo = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setDouble(2, produto.getPeso());
            stmt.setString(3, produto.getDimensoes());
            stmt.setString(4, produto.getEmpresaResponsavel());
            stmt.setBoolean(5, produto.isEhFragil());
            stmt.setString(6, produto.getCodigo());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new EntidadeNaoEncontradaException("Nao foi possivel atualizar: Produto '" + produto.getCodigo() + "' nao encontrado!");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(String codigo) throws EntidadeNaoEncontradaException, RegraNegocioException {
        String sql = "DELETE FROM produtos WHERE codigo = ?";

        try (PreparedStatement stmt = ConexaoDB.getInstancia().getConexao().prepareStatement(sql)) {
            stmt.setString(1, codigo);
            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas == 0) {
                throw new EntidadeNaoEncontradaException("Produto com codigo '" + codigo + "' nao encontrado para remocao!");
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new RegraNegocioException("Nao e possivel remover este produto pois ele esta vinculado a um ou mais pedidos!");
            }
            throw new PersistenciaException("Erro ao deletar produto: " + e.getMessage(), e);
        }
    }

    private Produto mapearProduto(ResultSet rs) throws SQLException {
        return new Produto(
                rs.getString("codigo"),
                rs.getString("nome"),
                rs.getDouble("peso"),
                rs.getString("dimensoes"),
                rs.getString("empresa_responsavel"),
                rs.getBoolean("eh_fragil")
        );
    }
}