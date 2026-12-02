package shopee.view;

import Shoppe.controller.ClienteController;
import Shoppe.controller.PedidoController;
import Shoppe.controller.ProdutoController;
import Shoppe.dao.DAOFactory;
import Shoppe.dao.IDAO;
import Shoppe.dto.ClienteDTO;
import Shoppe.dto.PedidoDTO;
import Shoppe.dto.ProdutoDTO;
import Shoppe.exception.EntidadeNaoEncontradaException;
import Shoppe.exception.PersistenciaException;
import Shoppe.exception.RegraNegocioException;
import Shoppe.model.Cliente;
import Shoppe.model.Pedido;
import Shoppe.model.Produto;
import Shoppe.model.StatusEntrega;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            // 1. PADRAO CRIACIONAL (FACTORY METHOD): cria os DAOs conectados ao PostgreSQL
            IDAO<Cliente, String> clienteDao = DAOFactory.criarClienteDAO();
            IDAO<Produto, String> produtoDao = DAOFactory.criarProdutoDAO();
            IDAO<Pedido, String> pedidoDao = DAOFactory.criarPedidoDAO();

            // 2. Instancia os Controllers
            ClienteController clienteController = new ClienteController(clienteDao, pedidoDao);
            ProdutoController produtoController = new ProdutoController(produtoDao);
            PedidoController pedidoController = new PedidoController(pedidoDao, clienteDao, produtoDao);

            // Insere dados iniciais no PostgreSQL apenas se o banco ainda estiver vazio
            carregarDadosIniciaisSeVazio(clienteController, produtoController);

            int opcao = -1;
            while (opcao != 0) {
                System.out.println("\n=========================================");
                System.out.println("   SISTEMA SHOPPE - POSTGRESQL (POO II)  ");
                System.out.println("=========================================");
                System.out.println("1. Gerenciar Clientes");
                System.out.println("2. Gerenciar Produtos");
                System.out.println("3. Gerenciar Pedidos (Decorator & Observer)");
                System.out.println("0. Sair");
                opcao = lerInteiro("Escolha uma opcao: ");

                switch (opcao) {
                    case 1:
                        menuClientes(clienteController);
                        break;
                    case 2:
                        menuProdutos(produtoController);
                        break;
                    case 3:
                        menuPedidos(pedidoController);
                        break;
                    case 0:
                        System.out.println("Encerrando o sistema. Ate mais!");
                        break;
                    default:
                        System.out.println("Opcao invalida! Tente novamente.");
                }
            }
        } catch (PersistenciaException e) {
            System.out.println("\n[ERRO CRITICO DE BANCO DE DADOS]: " + e.getMessage());
            System.out.println("Verifique se o PostgreSQL esta rodando e se a senha em ConexaoDB.java esta correta.");
        } finally {
            scanner.close();
        }
    }

    // ==================== MENU DE CLIENTES ====================
    private static void menuClientes(ClienteController controller) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU CLIENTES ---");
            System.out.println("1. Cadastrar Cliente");
            System.out.println("2. Listar Todos os Clientes (Ordenados)");
            System.out.println("3. Buscar Cliente por CPF");
            System.out.println("4. Filtrar Clientes por Nome (Stream/Lambda)");
            System.out.println("5. Atualizar Cliente");
            System.out.println("6. Remover Cliente");
            System.out.println("0. Voltar");
            op = lerInteiro("Opcao: ");

            try {
                switch (op) {
                    case 1:
                        System.out.print("CPF: ");
                        String cpf = scanner.nextLine();
                        System.out.print("Nome: ");
                        String nome = scanner.nextLine();
                        System.out.print("Endereco: ");
                        String endereco = scanner.nextLine();

                        controller.cadastrarCliente(cpf, nome, endereco);
                        System.out.println("Cliente salvo no PostgreSQL com sucesso!");
                        break;

                    case 2:
                        List<ClienteDTO> clientes = controller.listarClientes();
                        if (clientes.isEmpty()) {
                            System.out.println("Nenhum cliente cadastrado.");
                        } else {
                            clientes.forEach(System.out::println);
                        }
                        break;

                    case 3:
                        System.out.print("Digite o CPF para busca: ");
                        String cpfBusca = scanner.nextLine();
                        ClienteDTO encontrado = controller.buscarCliente(cpfBusca);
                        System.out.println("Encontrado -> " + encontrado);
                        break;

                    case 4:
                        System.out.print("Digite parte do nome: ");
                        String trecho = scanner.nextLine().trim().toLowerCase();
                        List<ClienteDTO> filtrados = controller.filtrarClientes(
                                c -> c.getNome().toLowerCase().contains(trecho)
                        );
                        if (filtrados.isEmpty()) {
                            System.out.println("Nenhum cliente encontrado com esse nome.");
                        } else {
                            filtrados.forEach(System.out::println);
                        }
                        break;

                    case 5:
                        System.out.print("CPF do cliente que deseja atualizar: ");
                        String cpfAtualizar = scanner.nextLine();
                        System.out.print("Novo Nome: ");
                        String novoNome = scanner.nextLine();
                        System.out.print("Novo Endereco: ");
                        String novoEndereco = scanner.nextLine();

                        controller.atualizarCliente(cpfAtualizar, novoNome, novoEndereco);
                        System.out.println("Cliente atualizado no banco!");
                        break;

                    case 6:
                        System.out.print("CPF do cliente para remover: ");
                        String cpfRemover = scanner.nextLine();
                        controller.removerCliente(cpfRemover);
                        System.out.println("Cliente removido do banco!");
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }
            } catch (RegraNegocioException | EntidadeNaoEncontradaException | IllegalArgumentException | PersistenciaException e) {
                System.out.println("AVISO: " + e.getMessage());
            }
        }
    }

    // ==================== MENU DE PRODUTOS ====================
    private static void menuProdutos(ProdutoController controller) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU PRODUTOS ---");
            System.out.println("1. Cadastrar Produto");
            System.out.println("2. Listar Todos os Produtos");
            System.out.println("3. Buscar Produto por Codigo");
            System.out.println("4. Listar Apenas Produtos Frageis (Stream)");
            System.out.println("5. Atualizar Produto");
            System.out.println("6. Remover Produto");
            System.out.println("0. Voltar");
            op = lerInteiro("Opcao: ");

            try {
                switch (op) {
                    case 1:
                        System.out.print("Codigo do Produto: ");
                        String codigo = scanner.nextLine();
                        System.out.print("Nome: ");
                        String nome = scanner.nextLine();
                        double peso = lerDouble("Peso (kg): ");
                        System.out.print("Dimensoes (ex: 20x15x10cm): ");
                        String dimensoes = scanner.nextLine();
                        System.out.print("Empresa Responsavel: ");
                        String empresa = scanner.nextLine();
                        boolean fragil = lerBooleano("E fragil? (S/N): ");

                        controller.cadastrarProduto(codigo, nome, peso, dimensoes, empresa, fragil);
                        System.out.println("Produto salvo no PostgreSQL!");
                        break;

                    case 2:
                        List<ProdutoDTO> produtos = controller.listarProdutos();
                        if (produtos.isEmpty()) {
                            System.out.println("Nenhum produto cadastrado.");
                        } else {
                            produtos.forEach(System.out::println);
                        }
                        break;

                    case 3:
                        System.out.print("Digite o codigo do produto: ");
                        String codBusca = scanner.nextLine();
                        ProdutoDTO encontrado = controller.buscarProduto(codBusca);
                        System.out.println("Encontrado -> " + encontrado);
                        break;

                    case 4:
                        List<ProdutoDTO> frageis = controller.listarProdutosFrageis();
                        if (frageis.isEmpty()) {
                            System.out.println("Nenhum produto fragil cadastrado.");
                        } else {
                            System.out.println("--- Produtos Frageis ---");
                            frageis.forEach(System.out::println);
                        }
                        break;

                    case 5:
                        System.out.print("Codigo do produto que deseja atualizar: ");
                        String codAtualizar = scanner.nextLine();
                        System.out.print("Novo Nome: ");
                        String novoNome = scanner.nextLine();
                        double novoPeso = lerDouble("Novo Peso (kg): ");
                        System.out.print("Novas Dimensoes: ");
                        String novasDimensoes = scanner.nextLine();
                        System.out.print("Nova Empresa Responsavel: ");
                        String novaEmpresa = scanner.nextLine();
                        boolean novoFragil = lerBooleano("E fragil? (S/N): ");

                        controller.atualizarProduto(codAtualizar, novoNome, novoPeso, novasDimensoes, novaEmpresa, novoFragil);
                        System.out.println("Produto atualizado no banco!");
                        break;

                    case 6:
                        System.out.print("Codigo do produto para remover: ");
                        String codRemover = scanner.nextLine();
                        controller.removerProduto(codRemover);
                        System.out.println("Produto removido do banco!");
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }
            } catch (RegraNegocioException | EntidadeNaoEncontradaException | IllegalArgumentException | PersistenciaException e) {
                System.out.println("AVISO: " + e.getMessage());
            }
        }
    }

    // ==================== MENU DE PEDIDOS ====================
    private static void menuPedidos(PedidoController controller) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- MENU PEDIDOS ---");
            System.out.println("1. Criar Novo Pedido");
            System.out.println("2. Adicionar Produto ao Pedido (Recalcula Frete Decorator)");
            System.out.println("3. Atualizar Status do Pedido (Dispara Observer)");
            System.out.println("4. Listar Todos os Pedidos");
            System.out.println("5. Buscar Pedido por ID (Detalhado com Itens)");
            System.out.println("6. Filtrar Pedidos por Status (Stream)");
            System.out.println("7. Ver Faturamento Total de Frete (Stream)");
            System.out.println("8. Remover Pedido");
            System.out.println("0. Voltar");
            op = lerInteiro("Opcao: ");

            try {
                switch (op) {
                    case 1:
                        System.out.print("ID do Pedido (ex: PED01): ");
                        String idPedido = scanner.nextLine();
                        System.out.print("CPF do Cliente: ");
                        String cpfCliente = scanner.nextLine();

                        PedidoDTO criado = controller.criarPedido(idPedido, cpfCliente);
                        System.out.println("Pedido criado! " + criado);
                        break;

                    case 2:
                        System.out.print("ID do Pedido: ");
                        String idPedAdd = scanner.nextLine();
                        System.out.print("Codigo do Produto: ");
                        String codProdAdd = scanner.nextLine();

                        PedidoDTO atualizado = controller.adicionarProdutoAoPedido(idPedAdd, codProdAdd);
                        System.out.println("Produto adicionado e frete recalculado!");
                        System.out.printf("Peso Total: %.2fkg | Novo Frete: R$ %.2f%n",
                                atualizado.getPesoTotal(), atualizado.getValorFrete());
                        break;

                    case 3:
                        System.out.print("ID do Pedido: ");
                        String idPedStatus = scanner.nextLine();
                        StatusEntrega[] todosStatus = StatusEntrega.values();
                        System.out.println("Escolha o novo status:");
                        for (int i = 0; i < todosStatus.length; i++) {
                            System.out.println((i + 1) + ". " + todosStatus[i]);
                        }
                        int escolhaStatus = lerInteiro("Numero do status: ");
                        if (escolhaStatus < 1 || escolhaStatus > todosStatus.length) {
                            System.out.println("Status invalido!");
                        } else {
                            controller.atualizarStatusPedido(idPedStatus, todosStatus[escolhaStatus - 1]);
                            System.out.println("Status atualizado e salvo no PostgreSQL!");
                        }
                        break;

                    case 4:
                        List<PedidoDTO> pedidos = controller.listarPedidos();
                        if (pedidos.isEmpty()) {
                            System.out.println("Nenhum pedido cadastrado.");
                        } else {
                            pedidos.forEach(System.out::println);
                        }
                        break;

                    case 5:
                        System.out.print("Digite o ID do Pedido: ");
                        String idBusca = scanner.nextLine();
                        PedidoDTO pedidoDto = controller.buscarPedido(idBusca);
                        System.out.println(pedidoDto);
                        System.out.println("Data de criacao: " + pedidoDto.getDataSaida());
                        System.out.println("Itens do pedido:");
                        if (pedidoDto.getItens().isEmpty()) {
                            System.out.println("  (Nenhum produto adicionado ainda)");
                        } else {
                            pedidoDto.getItens().forEach(item -> System.out.println("  - " + item));
                        }
                        break;

                    case 6:
                        StatusEntrega[] listaStatus = StatusEntrega.values();
                        for (int i = 0; i < listaStatus.length; i++) {
                            System.out.println((i + 1) + ". " + listaStatus[i]);
                        }
                        int idx = lerInteiro("Filtrar por qual status? ");
                        if (idx >= 1 && idx <= listaStatus.length) {
                            List<PedidoDTO> filtrados = controller.listarPedidosPorStatus(listaStatus[idx - 1]);
                            if (filtrados.isEmpty()) {
                                System.out.println("Nenhum pedido com esse status.");
                            } else {
                                filtrados.forEach(System.out::println);
                            }
                        } else {
                            System.out.println("Opcao invalida!");
                        }
                        break;

                    case 7:
                        Double totalFrete = controller.calcularFaturamentoTotalFrete();
                        System.out.printf("Faturamento total acumulado em fretes: R$ %.2f%n", totalFrete);
                        break;

                    case 8:
                        System.out.print("ID do Pedido para remover: ");
                        String idRemover = scanner.nextLine();
                        controller.removerPedido(idRemover);
                        System.out.println("Pedido removido do banco!");
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }
            } catch (RegraNegocioException | EntidadeNaoEncontradaException | IllegalArgumentException | PersistenciaException e) {
                System.out.println("AVISO: " + e.getMessage());
            }
        }
    }

    // ==================== METODOS AUXILIARES ====================
    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas um numero inteiro valido!");
            }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                String entrada = scanner.nextLine().trim().replace(",", ".");
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero decimal valido (ex: 1.5)!");
            }
        }
    }

    private static boolean lerBooleano(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String resp = scanner.nextLine().trim().toUpperCase();
            if (resp.equals("S") || resp.equals("SIM")) {
                return true;
            } else if (resp.equals("N") || resp.equals("NAO") || resp.equals("NÃO")) {
                return false;
            }
            System.out.println("Responda com S (Sim) ou N (Nao).");
        }
    }

    private static void carregarDadosIniciaisSeVazio(ClienteController cc, ProdutoController pc) {
        try {
            if (cc.listarClientes().isEmpty()) {
                cc.cadastrarCliente("111", "Maria Eduarda", "Rua das Flores, 123");
                cc.cadastrarCliente("222", "Joao Silva", "Av. Central, 456");
            }
            if (pc.listarProdutos().isEmpty()) {
                pc.cadastrarProduto("P01", "Fone Bluetooth", 0.25, "10x8x4cm", "Shoppe Express", false);
                pc.cadastrarProduto("P02", "Caneca de Porcelana", 0.40, "12x10x10cm", "Correios", true);
                pc.cadastrarProduto("P03", "Monitor Gamer 27pol", 4.50, "65x45x15cm", "Jadlog", true);
            }
        } catch (RegraNegocioException ignored) {
        }
    }
}