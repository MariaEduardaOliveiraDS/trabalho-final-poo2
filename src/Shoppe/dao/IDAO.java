package Shoppe.dao;

import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.RegraNegocioException;
import java.util.List;

/**
 * Contrato generico de persistencia CRUD.
 * @param <T>  Tipo da Entidade (ex: Cliente, Produto, Pedido)
 * @param <ID> Tipo do Identificador / Chave Primaria (ex: String)
 */
public interface IDAO<T, ID> {

    void salvar(T objeto) throws RegraNegocioException;

    List<T> listarTodos();

    T buscarPorId(ID id) throws EntidadeNaoEncontradaException;

    void atualizar(T objeto) throws EntidadeNaoEncontradaException;

    void deletar(ID id) throws EntidadeNaoEncontradaException, RegraNegocioException;
}