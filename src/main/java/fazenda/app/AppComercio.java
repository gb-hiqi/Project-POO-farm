package fazenda.app;

import fazenda.connection.*;
import fazenda.data.BancoDados;
import fazenda.exception.*;
import fazenda.model.Trator;
import fazenda.model.animals.Animal;
import fazenda.model.commercial.*;
import fazenda.model.employees.Funcionario;
import fazenda.model.employees.Motorista;
import fazenda.model.interfaces.*;
import fazenda.model.products.*;
import fazenda.util.Teclado;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class AppComercio {
    private static Scanner Scanner = Teclado.SCANNER;
    private static Fazenda fazenda;
    // Para rodar este modulo sozinho (sem passar pelo Main)
    public static void main(String[] args) {
        Fazenda propria = new Fazenda(10000000.0);
        try {
            BancoDados.carregarComercio(propria);
        } catch (FazendaException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
            return;
        }
        iniciar(propria);
    }

    // Chamado pelo Main, usando a fazenda compartilhada
    public static void iniciar(Fazenda f) {
        fazenda = f;
        System.out.println("----------Fazenda da Tia Joana----------");
        try {
            int opcao = -1;
            do {
                try {
                mostrarMenu();
                System.out.print("Escolha uma opcao: ");
                opcao = Scanner.nextInt();
                Scanner.nextLine();
                executar(opcao);
                } catch (InputMismatchException e) {
                    System.out.println("Digite um numero como opcao.");
                    Scanner.nextLine();
                    opcao = -1;
                }
            } while (opcao != 0);            
        } finally {
            // Scanner.close();
        }     
    }

    public static void mostrarMenu() {
        System.out.println("\n1. Cadastrar cliente");
        System.out.println("2. Listar clientes");
        System.out.println("3. Consultar produtos a venda");
        System.out.println("4. Consultar estoque");
        System.out.println("5. Registrar pedido");
        System.out.println("6. Ver fila de entregas");
        System.out.println("7. Realizar entrega");
        System.out.println("8. Consultar vendas");
        System.out.println("0. Sair");
    }

    private static void executar(int opcao) {
        try {
            switch(opcao) {
                case 1:
                    cadastrarCliente();
                    break;
                case 2:
                    listarClientes();
                    break;
                case 3:
                    listarProdutosAVenda();
                    break;
                case 4:
                    consultarEstoque();
                    break;
                case 5:
                    registrarPedido();
                    break;
                case 6:
                    mostrarFilaEntregas();
                    break;
                case 7:
                    realizarEntrega();
                    break;
                case 8: 
                    consultarVendas();
                    break;
                case 0:
                    System.out.println("Saindo da area comercial...");
                    break;
                default:
                    System.out.println("Opcao invalida, tente outra opcao.");
            }
        } catch (FazendaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void cadastrarCliente() {
        System.out.print("Nome: ");
        String nome = Scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = Scanner.nextLine();

        Cliente c = null;
        try {
            c = new Cliente(nome, cpf);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        if (c == null) {
            System.out.println("\n  Falha no cadastro.");
            return;
        }
        fazenda.getClientes().adicionar(c);
        System.out.println("Cadastrado: " + c);
    }

    private static void listarClientes() {
        List<Cliente> c = fazenda.getClientes().listarTodos();
        if(c.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado ainda.");
            return;
        }
        System.out.println("Clientes:");
        for(Cliente t : c) {
            System.out.println(t);
        }
    }

    private static void listarProdutosAVenda() {
        List<Vendavel> v = fazenda.listarItensVendavels();
        if(v.isEmpty()) {
            System.out.println("Nao tem itens para venda no momento.");
            return;
        }
        System.out.println("Itens para venda:");
        for(Vendavel t : v) {
            System.out.println("R$ " + String.format("%10.2f", t.getPreco()) + "  <-  " + t);
        }
    }

    private static void consultarEstoque() {
        List<Produto> p = fazenda.getEstoque().listarTodos();
        if(p.isEmpty()) {
            System.out.println("Nao tem produtos no estoque.");
            return;
        }
        System.out.println("Produtos do estoque:");
        double total = 0;
        for(Produto t : p) {
            System.out.println(t);
            total += t.getPrecoUnitario() * t.getQuantidade();
        }
        System.out.println("Valor total no estoque: R$ " + String.format("%.2f", total));
    }

    private static void registrarPedido() throws FazendaException {
        listarClientes();
        System.out.print("CPF do cliente: ");
        String cpf = Scanner.nextLine();
        Cliente cliente = null;

        for(Cliente c : fazenda.getClientes().listarTodos()) {
            if(c.getCpf().equals(cpf)) {
                cliente = c;
                break;
            }
        }
        if (cliente == null) {
            throw new ItemNaoEncontradoException("Cliente nao encontrado.");
        }

        System.out.println("O que sera comprado?\n1 - Produto do estoque\n2 - Animal\n3 - Trator");
        int tipo = 0;
        boolean valido = false;
        do {
            try {
                System.out.print("Opcao: ");
                tipo = Scanner.nextInt();
                Scanner.nextLine();
                valido = true;
            } catch (InputMismatchException e) {
                System.out.println("Opcao invalida. Digite apenas numeros.");
                Scanner.nextLine();
            }
        } while (!valido);

        Vendavel item = null;
        int quantidade;

        if(tipo == 1) {
            List<Produto> produtos = fazenda.getEstoque().listarTodos();
            if(produtos.isEmpty()) {
                System.out.println("Estoque vazio.");
                return;
            }
            for(int i = 0; i < produtos.size(); i++) {
                System.out.println((i+1) + " - " + produtos.get(i));
            }

            int escolha = 0;
            valido = false;
            do {
                try {
                    System.out.print("Numero do produto: ");
                    escolha = Scanner.nextInt();
                    Scanner.nextLine();
                    valido = true;
                } catch (InputMismatchException e) {
                    System.out.println("Numero invalido. Digite apenas numeros inteiros.");
                    Scanner.nextLine();
                }
            } while (!valido);

            if (escolha < 1 || escolha > produtos.size()) {
                System.out.println("Produto invalido.");
                return;
            }
            Produto produto = produtos.get(escolha - 1);
            System.out.println("Disponivel: " + fazenda.getEstoque().consultar(produto.getNome()));

            quantidade = 0;
            valido = false;
            do {
                try {
                    System.out.print("Quantidade: ");
                    quantidade = Scanner.nextInt();
                    Scanner.nextLine();
                    if (quantidade <= 0) {
                        throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
                    }
                    valido = true;
                } catch (InputMismatchException e) {
                    System.out.println("Quantidade invalida. Digite apenas numeros inteiros.");
                    Scanner.nextLine();
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            } while (!valido);

            item = produto;
        } else if(tipo == 2) {
            for (Animal a : fazenda.getAnimal().listarTodos()) {
                System.out.println(a);
            }
            System.out.print("Nome do animal: ");
            String nome = Scanner.nextLine();

            for(Animal a: fazenda.getAnimal().listarTodos()) {
                if(a.getNome().equals(nome)) {
                    item = a;
                    break;
                }
            }
            if (item == null) {
                throw new ItemNaoEncontradoException("Animal nao encontrado.");
            }
            quantidade = 1;
        } else if(tipo == 3) {
            for (Trator t : fazenda.getTratores().listarTodos()) {
                System.out.println(t);
            }
            System.out.print("Modelo do trator: ");
            String modelo = Scanner.nextLine();
            for(Trator t : fazenda.getTratores().listarTodos()) {
                if(t.getModelo().equalsIgnoreCase(modelo)) {
                    item = t;
                    break;
                }
            }
            if (item == null) {
                throw new ItemNaoEncontradoException("Trator nao encontrado.");
            }
            quantidade = 1;
        } else {
            System.out.println("Opcao invalida.");
            return;
        }

        Pedido pedido = null;
        try {
            pedido = new Pedido(cliente, item, quantidade);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        if (pedido == null) {
            System.out.println("\n  Falha ao registrar o pedido.");
            return;
        }
        fazenda.registrarPedido(pedido);
        System.out.println("Pedido registrado na fila de entregas: " + pedido);
    }

    private static void mostrarFilaEntregas() {
        List<Pedido> p = fazenda.getPedidosPendentes();
        if(p.isEmpty()) {
            System.out.println("Nao tem pedidos na fila de espera para entregar.");
            return;
        }
        System.out.println("Fila de entregas: (Primeiro = Proximo a sair)");
        for(Pedido t : p) {
            System.out.println(t);
        }
    }

    private static void realizarEntrega() throws FazendaException {
        if (fazenda.getPedidosPendentes().isEmpty()) {
            System.out.println("Fila de entregas vazia.");
            return;
        }
        System.out.println("Funcionarios: ");
        for (Funcionario f : fazenda.getFuncionarios().listarTodos()) {
            System.out.println(f);
        }
        int cadastro = 0;
        boolean valido = false;
        do {
            try {
                System.out.print("Cadastro do motorista: ");
                cadastro = Scanner.nextInt();
                Scanner.nextLine();
                valido = true;
            } catch (InputMismatchException e) {
                System.out.println("Cadastro invalido. Digite apenas numeros.");
                Scanner.nextLine();
            }
        } while (!valido);

        Funcionario funcionario = null;
        for(Funcionario f : fazenda.getFuncionarios().listarTodos()) {
            if(f.getCadastro() == cadastro) {
                funcionario = f;
                break;
            }
        }
        if (funcionario == null) {
            throw new ItemNaoEncontradoException("Funcionario nao encontrado.");
        }
        if(!(funcionario instanceof Motorista)) {
            System.out.println(funcionario.getNome() + " nao e motorista.");
            return;
        }
        Motorista motorista = (Motorista) funcionario;

        try {
            Venda venda = fazenda.despacharProximaEntrega(motorista);
            System.out.println("Entrega realizada! Venda registrada: " + venda);
            System.out.println("Km rodados por " + motorista.getNome() + ": " + motorista.getKmRodados() + " | Caixa: R$ " + String.format("%.2f", fazenda.getCaixa()));
        } catch (EstoqueInsuficienteException e) {
            System.out.println("Pedido cancelado por falta de produto. " + e.getMessage());
        }
    }

    private static void consultarVendas() {
        List<Venda> v = fazenda.getVendas().listarTodos();
        if(v.isEmpty()) {
            System.out.println("Nenhuma venda registrada.");
            return;
        }
        double total = 0;
        System.out.println("Vendas realizadas: ");
        for(Venda t : v) {
            System.out.println(t);
            total += t.calcularTotal();
        }
        System.out.println("Total vendido: R$ " + String.format("%.2f", total) + " | Caixa: R$ " + String.format("%.2f", fazenda.getCaixa()));
    }
}
