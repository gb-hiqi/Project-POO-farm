package fazenda.app;

import fazenda.connection.*;
import fazenda.data.BancoDados;
import fazenda.exception.*;
import fazenda.model.commercial.*;
import fazenda.model.employees.*;
import fazenda.model.interfaces.*;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class AppRH {
    private static boolean dadosCarregados = false;
    private static Fazenda fazenda = new Fazenda(100000000.0);
    private static Scanner Scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if(!dadosCarregados) {
            try {
                BancoDados.carregarRH(fazenda);
            } catch (FazendaException e) {
                System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
                return;
            }
            dadosCarregados = true;
        }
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

    private static void mostrarMenu() {
        System.out.println("\n1. Cadastrar funcionario");
        System.out.println("2. Cadastrar fornecedor");
        System.out.println("3. Listar funcionarios");
        System.out.println("4. Listar fornecedores");
        System.out.println("5. Alterar turno de um funcionario");
        System.out.println("6. Consultar pagamentos");
        System.out.println("7. Pagar um funcionario");
        System.out.println("8. Pagar todos (funcionarios e fornecedores)");
        System.out.println("0. Sair");
    }

    private static void executar(int opcao) {
        try {
            switch (opcao) {
                case 1: 
                    cadastrarFuncionario(); 
                    break;
                case 2: 
                    cadastrarFornecedor(); 
                    break;
                case 3: 
                    listarFuncionarios(); 
                    break;
                case 4: 
                    listarFornecedores(); 
                    break;
                case 5: 
                    alterarTurno(); 
                    break;
                case 6: 
                    consultarPagamentos(); 
                    break;
                case 7: 
                    pagarFuncionario(); 
                    break;
                case 8: 
                    pagarTodos(); 
                    break;
                case 0: 
                    System.out.println("Saindo da area RH..."); 
                    break;
                default: 
                    System.out.println("Opcao invalida.");
            }
        } catch (FazendaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void cadastrarFuncionario() {
        System.out.println("Tipo: 1-Gerente 2-Agricultor 3-Mecanico 4-Veterinario 5-Motorista");
        int tipo = lerInteiro("Tipo: ");

        if(tipo < 1 || tipo > 5) {
            System.out.println("Tipo invalido.");
            return;
        }

        System.out.print("Nome: ");
        String nome = Scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = Scanner.nextLine();

        boolean valido = false;
        double salario = 0.0;
        do {
        try {
            System.out.print("Salario: R$ ");
            salario = Scanner.nextDouble();
            Scanner.nextLine();
            if (salario <= 0) {
                throw new IllegalArgumentException("O salario deve ser maior que zero.");
            }
            valido = true;
        } catch (InputMismatchException e) {
            System.out.println("Salario invalido. Digite apenas numeros.");
            Scanner.nextLine();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        } while (!valido);

        String turno = lerTurno();

        int cadastro = fazenda.getFuncionarios().listarTodos().size() + 1;

        Funcionario novo = null;
        if(tipo == 1) {
            System.out.print("Setor: ");
            String setor = Scanner.nextLine();
            double bonus = 0.0;
            valido = false;
            do {
                try {
                    System.out.print("Bonus: R$ ");
                    bonus = Scanner.nextDouble();
                    Scanner.nextLine();
                    if (bonus <= 0) {
                        throw new IllegalArgumentException("O bonus deve ser maior que zero.");
                    }
                    valido = true;
                } catch (InputMismatchException e) {
                    System.out.println("Bonus invalido. Digite apenas numeros.");
                    Scanner.nextLine();
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
        } while (!valido);

            try {
                novo = new Gerente(cadastro, nome, cpf, turno, salario, bonus, setor);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }

        } else if(tipo == 2) {
            System.out.print("Cultura (ex.: Soja, Milho): ");
            String cultura = Scanner.nextLine();   
            try {
                novo = new Agricultor(cadastro, nome, cpf, turno, salario, cultura);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } else if(tipo == 3) {
            Mecanico mecanico = new Mecanico(cadastro, nome, cpf, turno, salario);
            System.out.print("Digite as ferramentas separadas por virgula: ");
            String[] lista = Scanner.nextLine().split(",");
            for(String ferramenta : lista) {
                if(!ferramenta.trim().isEmpty()) {
                    mecanico.adicionarFerramentas(ferramenta.trim());
                }
            }
            try {
                novo = mecanico;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        } else if(tipo == 4) {
            System.out.print("CRMV: ");
            String crmv = Scanner.nextLine();
            novo = new Veterinario(cadastro, nome, cpf, turno, salario, crmv);
        } else {
            System.out.print("CNH: ");
            String cnh = Scanner.nextLine();
            novo = new Motorista(cadastro, nome, cpf, turno, salario, cnh);
        }
        if(novo == null) {
            System.out.println("\n  Falha no cadastro.");
            return;
        }
        fazenda.getFuncionarios().adicionar(novo);
        System.out.println("Cadastrado: " + novo);
    }

    private static void cadastrarFornecedor() {
        System.out.print("Nome da empresa: ");
        String nome = Scanner.nextLine();
        System.out.print("CNPJ: ");
        String cnpj = Scanner.nextLine();
        
        double valor = 0.0;
        boolean valido = false;

        Fornecedor fornecedor = null;

        do{
            try {
            System.out.print("Valor do contrato: R$ ");
            valor = Scanner.nextDouble();
            Scanner.nextLine();
            if(valor <= 0) {
                throw new IllegalArgumentException("O valor do contrato tem que ser maior do que zero.");
            }
            valido = true;
        } catch (InputMismatchException e) {
            System.out.println("Valor do contrato invalido. Digite apenas numeros.");
            Scanner.nextLine();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        } while(!valido);
        
        try {
            fornecedor = new Fornecedor(nome, cnpj, valor);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        if(fornecedor == null) {
            System.out.println("O cadastro falhou.");
            return;
        }
        fazenda.getFornecedores().adicionar(fornecedor);
        System.out.println("Cadastrado: " + fornecedor);
    }

    private static void listarFuncionarios() {
        List<Funcionario> lista = fazenda.getFuncionarios().listarTodos();
        if(lista.isEmpty()) {
            System.out.println("Nenhum funcionario cadastrado.");
            return;
        }
        System.out.println("Funcionarios:");
        for(Funcionario f : lista) {
            System.out.println(f);
        }
    }

    private static void listarFornecedores() {
        List<Fornecedor> lista = fazenda.getFornecedores().listarTodos();
        if(lista.isEmpty()) {
            System.out.println("Nenhum fornecedor cadastrado.");
            return;
        }
        System.out.println("Fornecedores:");
        for(Fornecedor f : lista) {
            System.out.println(f);
        }
    }

    private static void alterarTurno() throws ItemNaoEncontradoException {
        listarFuncionarios();
        Funcionario autorizador = escolherFuncionario("Cadastro do GERENTE que autoriza a mudanca: ");
        if (!(autorizador instanceof Gerente)) {
            System.out.println(autorizador.getNome() + " nao e gerente. So o gerente pode alterar turnos.");
            return;
        }

        Gerente gerente = (Gerente) autorizador;

        Funcionario funcionario = escolherFuncionario("Cadastro do funcionario que vai mudar de turno: ");
        String novoTurno = lerTurno();
        gerente.alterarTurno(funcionario, novoTurno);
        System.out.println("Turno de " + funcionario.getNome() + " agora e: " + funcionario.getTurno());
    }

    private static void consultarPagamentos() {
        List<Pagavel> lista = new ArrayList<>();
        lista.addAll(fazenda.getFuncionarios().listarTodos());
        lista.addAll(fazenda.getFornecedores().listarTodos());

        System.out.println("Pagamentos:");
        for (Pagavel p : lista) {
            System.out.println("R$ " + String.format("%10.2f", p.getValorPagamento()) + "  <-  " + p);
        }
        System.out.println("Total a pagar: R$ " + String.format("%.2f", fazenda.calcularTotalPagamentos()));
        System.out.println("Caixa atual:   R$ " + String.format("%.2f", fazenda.getCaixa()));
    }

    private static void pagarFuncionario() throws FazendaException {
        listarFuncionarios();
        Funcionario f = escolherFuncionario("Cadastro do funcionario a pagar: ");
        fazenda.pagar(f);
        System.out.println("Pago R$ " + String.format("%.2f", f.getValorPagamento()) + " para " + f.getNome() + ". Caixa atual: R$ " + String.format("%.2f", fazenda.getCaixa()));
    }

    private static void pagarTodos() {
        double total = fazenda.calcularTotalPagamentos();
        try {
            fazenda.pagarTodos();
            System.out.println("Pagamentos realizados: R$ " + String.format("%.2f", total) + ". Caixa atual: R$ " + String.format("%.2f", fazenda.getCaixa()));
        } catch (SaldoInsuficienteException e) {
            System.out.println("Nenhum pagamento foi feito. " + e.getMessage());
        }
    }

     //Auxiliares

    private static Funcionario escolherFuncionario(String mensagem) throws ItemNaoEncontradoException {
        int num = 0;
        boolean valido = false;
        do {
            try {
                System.out.print(mensagem);
                num = Scanner.nextInt();
                Scanner.nextLine();
                valido = true;
            } catch (InputMismatchException e) {
                System.out.println("Cadastro invalido. Digite apenas numeros.");
                Scanner.nextLine();
            }
        } while (!valido);

        for(Funcionario t : fazenda.getFuncionarios().listarTodos()) {
            if(num == t.getCadastro()) {
                return t;
            }
        }
        throw new ItemNaoEncontradoException("Funcionario nao encontrado.");
    }

    private static String lerTurno() {
        while (true) {
            int opcao = lerInteiro("Turno (1-Manha, 2-Tarde, 3-Noite): ");
            if (opcao == 1) return "Manha";
            if (opcao == 2) return "Tarde";
            if (opcao == 3) return "Noite";
            System.out.println("Turno invalido.");
        }
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                int numero = Scanner.nextInt();
                Scanner.nextLine();
                return numero;
            } catch (InputMismatchException e) {
                System.out.println("Valor invalido. Digite apenas numeros inteiros.");
                Scanner.nextLine();
            }
        }
    }
}
