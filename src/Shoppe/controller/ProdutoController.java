package Shoppe.controller;

import Shoppe.dao.IDAO;
import Shoppe.dto.ProdutoDTO;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.mapper.ProdutoMapper;
import Shoppe.model.Produto;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ProdutoController {

    private final IDAO<Produto, String> produtoDao;
    private final ProdutoMapper mapper;

    public ProdutoController(IDAO<Produto, String> produtoDao) {
        this.produtoDao = produtoDao;
        this.mapper = new ProdutoMapper();
    }

    // Create
    public void cadastrarProduto(String codigo, String nome, double peso, String dimensoes, String empresaResponsavel, boolean ehFragil) throws RegraNegocioException {
        Produto novoProduto = new Produto(codigo, nome, peso, dimensoes, empresaResponsavel, ehFragil);
        produtoDao.salvar(novoProduto);
    }

    // Read (todos)
    public List<ProdutoDTO> listarProdutos() {
        return produtoDao.listarTodos().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // Read (por codigo)
    public ProdutoDTO buscarProduto(String codigo) throws EntidadeNaoEncontradaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um codigo de produto valido!");
        }
        return mapper.toDTO(produtoDao.buscarPorId(codigo.trim()));
    }

    // Filtro generico com interface funcional Predicate + Stream
    public List<ProdutoDTO> filtrarProdutos(Predicate<Produto> filtro) {
        return produtoDao.listarTodos().stream()
                .filter(filtro)
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // Atalho usando Method Reference (Produto::isEhFragil) como Predicate
    public List<ProdutoDTO> listarProdutosFrageis() {
        return filtrarProdutos(Produto::isEhFragil);
    }

    // Update
    public void atualizarProduto(String codigo, String novoNome, double novoPeso, String novasDimensoes, String novaEmpresa, boolean novoEhFragil) throws EntidadeNaoEncontradaException {
        Produto produto = produtoDao.buscarPorId(codigo.trim());
        produto.setNome(novoNome);
        produto.setPeso(novoPeso);
        produto.setDimensoes(novasDimensoes);
        produto.setEmpresaResponsavel(novaEmpresa);
        produto.setEhFragil(novoEhFragil);
        produtoDao.atualizar(produto);
    }

    // Delete
    public void removerProduto(String codigo) throws EntidadeNaoEncontradaException, RegraNegocioException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um codigo valido para remocao!");
        }
        produtoDao.deletar(codigo.trim());
    }
}