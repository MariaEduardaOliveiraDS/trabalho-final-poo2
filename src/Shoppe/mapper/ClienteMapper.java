package Shoppe.mapper;

import Shoppe.dto.ClienteDTO;
import Shoppe.model.Cliente;

public class ClienteMapper implements Mapper<Cliente, ClienteDTO> {

    @Override
    public ClienteDTO toDTO(Cliente entidade) {
        if (entidade == null) return null;
        return new ClienteDTO(
                entidade.getCpf(),
                entidade.getNome(),
                entidade.getEndereco(),
                0
        );
    }

    @Override
    public Cliente toEntity(ClienteDTO dto) {
        if (dto == null) return null;
        return new Cliente(
                dto.getCpf(),
                dto.getNome(),
                dto.getEndereco()
        );
    }
}