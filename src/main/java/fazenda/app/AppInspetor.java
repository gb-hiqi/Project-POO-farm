package fazenda.app;

import fazenda.connection.Fazenda;
import fazenda.data.BancoDados;
import fazenda.exception.FazendaException;
import fazenda.util.InspectorReflexao;
import java.util.List;
import java.util.Scanner;

public class AppInspetor {
    private static boolean dadosCarregados = false;
    private static Fazenda fazenda = new Fazenda(10000000.0);
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            if(!dadosCarregados) {
                if(!carregarDados()) {
                    return;
                }
                dadosCarregados = true;
            }

            System.out.println("----------Inspetor de Reflexao - Fazenda da Tia Joana----------");
            int opcao;
            do {
                mostrarMenu();
                opcao = lerInteiro("Escolha uma opcao: ");
                executar(opcao);
            } while(opcao != 0);
        } finally {
            // scanner.close();
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n1. Relatorio completo do projeto");
        System.out.println("2. Resumo do projeto");
        System.out.println("3. Hierarquia de classes");
        System.out.println("4. Interfaces e quem as implementa");
        System.out.println("5. Associacoes entre as classes");
        System.out.println("6. Listar as classes do projeto");
        System.out.println("7. Inspecionar uma classe");
        System.out.println("8. Inspecionar o estado da Fazenda");
        System.out.println("9. Inspecionar um item da Fazenda");
        System.out.println("0. Sair");
    }

    private static void executar(int opcao) {
        switch(opcao) {
            case 1:
                System.out.println(InspectorReflexao.relatorioCompleto());
                break;
            case 2:
                System.out.println(InspectorReflexao.resumo());
                break;
            case 3:
                System.out.println(InspectorReflexao.hierarquia());
                break;
            case 4:
                System.out.println(InspectorReflexao.interfaces());
                break;
            case 5:
                System.out.println(InspectorReflexao.associacoes());
                break;
            case 6:
                listarClasses();
                break;
            case 7:
                inspecionarClasse();
                break;
            case 8:
                mostrarObjeto(fazenda);
                break;
            case 9:
                inspecionarItem();
                break;
            case 0:
                System.out.println("Saindo do inspetor...");
                break;
            default:
                System.out.println("Opcao invalida.");
        }
    }

    private static boolean carregarDados() {

        //================  MODELO ANTIGO DE CARREGAMENTO 
        //System.out.println("Dados de exemplo para carregar na Fazenda:");
        //System.out.println("1. Operacional (funcionarios, animais, tratores)");
        //System.out.println("2. Comercial (cliente, estoque, pedido)");
        //System.out.println("3. Ambos");
        //int escolha = lerInteiro("Escolha: ");

        //try {
        //    switch(escolha) {
        //        case 1:
        //            BancoDados.carregarOperacional(fazenda);
        //            break;
        //        case 2:
        //            BancoDados.carregarComercio(fazenda);
        //            break;
        //        case 3:
        //            BancoDados.carregarOperacional(fazenda);
        //            BancoDados.carregarComercio(fazenda);
        //            break;
        //        default:
        //            System.out.println("Opcao invalida.");
        //            return false;
        //    }
        //} catch(FazendaException e) {
        //    System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
        //    return false;
        //}
        //================  MODELO ANTIGO DE CARREGAMENTO 

        try {
            BancoDados.carregarOperacional(fazenda);
            BancoDados.carregarComercio(fazenda);
        } catch (FazendaException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
            return false;
        }
        return true;
    }

    private static void listarClasses() {
        List<Class<?>> classes = InspectorReflexao.descobrirClasses();
        System.out.println("Classes do projeto (" + classes.size() + "):");
        for(int i = 0; i < classes.size(); i++) {
            System.out.println((i + 1) + ". " + classes.get(i).getName());
        }
    }

    private static void inspecionarClasse() {
        List<Class<?>> classes = InspectorReflexao.descobrirClasses();
        for(int i = 0; i < classes.size(); i++) {
            System.out.println((i + 1) + ". " + classes.get(i).getName());
        }
        System.out.print("Numero ou nome da classe (0 para voltar): ");
        String entrada = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";

        if(entrada.isEmpty() || entrada.equals("0")) {
            return;
        }

        Class<?> escolhida = null;
        try {
            int numero = Integer.parseInt(entrada);
            if(numero >= 1 && numero <= classes.size()) {
                escolhida = classes.get(numero - 1);
            }
        } catch(NumberFormatException e) {
            escolhida = InspectorReflexao.buscarClasse(entrada);
        }

        if(escolhida == null) {
            System.out.println("Classe nao encontrada: " + entrada);
            return;
        }
        System.out.println(InspectorReflexao.inspecionarClasse(escolhida));
    }

    private static void inspecionarItem() {
        System.out.println("\n1. Funcionario");
        System.out.println("2. Animal");
        System.out.println("3. Trator");
        System.out.println("4. Cliente");
        System.out.println("5. Produto do estoque");
        System.out.println("6. Pedido pendente");
        System.out.println("7. Problema tecnico");
        int tipo = lerInteiro("Escolha o tipo de item (0 para voltar): ");

        switch(tipo) {
            case 1:
                escolherEInspecionar(fazenda.getFuncionarios().listarTodos(), "Nenhum funcionario cadastrado.");
                break;
            case 2:
                escolherEInspecionar(fazenda.getAnimal().listarTodos(), "Nenhum animal cadastrado.");
                break;
            case 3:
                escolherEInspecionar(fazenda.getTratores().listarTodos(), "Nenhum trator cadastrado.");
                break;
            case 4:
                escolherEInspecionar(fazenda.getClientes().listarTodos(), "Nenhum cliente cadastrado.");
                break;
            case 5:
                escolherEInspecionar(fazenda.getEstoque().listarTodos(), "Estoque vazio.");
                break;
            case 6:
                escolherEInspecionar(fazenda.getPedidosPendentes(), "Nenhum pedido pendente.");
                break;
            case 7:
                escolherEInspecionar(fazenda.getProblemasTecnicos(), "Nenhum problema tecnico na fila.");
                break;
            case 0:
                break;
            default:
                System.out.println("Opcao invalida.");
        }
    }

    private static void escolherEInspecionar(List<?> itens, String mensagemVazia) {
        if(itens.isEmpty()) {
            System.out.println(mensagemVazia);
            return;
        }
        for(int i = 0; i < itens.size(); i++) {
            System.out.println((i + 1) + ". " + itens.get(i));
        }
        int numero = lerInteiro("Numero do item (0 para voltar): ");
        if(numero == 0) {
            return;
        }
        if(numero < 1 || numero > itens.size()) {
            System.out.println("Item invalido.");
            return;
        }
        mostrarObjeto(itens.get(numero - 1));
    }

    private static void mostrarObjeto(Object objeto) {
        System.out.print("Profundidade maxima (Enter para o padrao): ");
        String entrada = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

        if(entrada.isEmpty()) {
            System.out.println(InspectorReflexao.inspecionarObjeto(objeto));
            return;
        }
        try {
            System.out.println(InspectorReflexao.inspecionarObjeto(objeto, Integer.parseInt(entrada)));
        } catch(NumberFormatException e) {
            System.out.println("Profundidade invalida.");
        }
    }

    private static int lerInteiro(String mensagem) {
        System.out.print(mensagem);
        if(!scanner.hasNextLine()) {
            return 0;
        }
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch(NumberFormatException e) {
            return -1;
        }
    }
}