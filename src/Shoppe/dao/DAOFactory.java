package Shoppe.dao;

import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import Shoppe.model.Produto;


public class DAOFactory {

    public static IDAO<Cliente, String> criarClienteDAO() {
        return new ClienteDao();
    }

    public static IDAO<Produto, String> criarProdutoDAO() {
        return new ProdutoDAO();
    }

    public static IDAO<Pedido, String> criarPedidoDAO() {
        return new PedidoDAO();
    }
}