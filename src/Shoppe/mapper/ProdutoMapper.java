package Shoppe.mapper;

import Shoppe.dto.ProdutoDTO;
import Shoppe.model.Produto;

public class ProdutoMapper implements Mapper<Produto, ProdutoDTO> {

    @Override
    public ProdutoDTO toDTO(Produto entidade) {
        if (entidade == null) return null;
        return new ProdutoDTO(
                entidade.getCodigo(),
                entidade.getNome(),
                entidade.getPeso(),
                entidade.getDimensoes(),
                entidade.getEmpresaResponsavel(),
                entidade.isEhFragil()
        );
    }

    @Override
    public Produto toEntity(ProdutoDTO dto) {
        if (dto == null) return null;
        return new Produto(
                dto.getCodigo(),
                dto.getNome(),
                dto.getPeso() != null ? dto.getPeso() : 0.0,
                dto.getDimensoes(),
                dto.getEmpresaResponsavel(),
                Boolean.TRUE.equals(dto.getEhFragil())
        );
    }
}