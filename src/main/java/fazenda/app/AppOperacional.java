package fazenda.app;

import fazenda.connection.*;
import fazenda.data.*;
import fazenda.exception.*;
import fazenda.model.ProblemaTecnico;
import fazenda.model.Trator;
import fazenda.model.animals.*;
import fazenda.model.employees.*;
import fazenda.model.products.*;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;


public class AppOperacional {
    private static Fazenda fazenda = new Fazenda(10000000.0);
    private static Scanner Scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
        BancoDados.carregarOperacional(fazenda);
        } catch (FazendaException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
            return;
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
            Scanner.close();
        }

    }

    private static void mostrarMenu() {
        System.out.println("\n1. Cadastrar animal");
        System.out.println("2. Cadastrar trator");
        System.out.println("3. Consultar a saude dos animais");
        System.out.println("4. Listar tratores");
        System.out.println("5. Realizar colheita");
        System.out.println("6. Ordenhar vacas");
        System.out.println("7. Coletar ovos");
        System.out.println("8. Tratar animal");
        System.out.println("9. Reportar problema tecnico");
        System.out.println("10. Realizar manutencao do proximo na fila");
        System.out.println("11. Ver fila de manutencao");
        System.out.println("12. Consultar estoque");
        System.out.println("0. Sair");
    }

    private static void executar(int opcao) {
        try {
            switch (opcao) {
                case 1: 
                    cadastrarAnimal(); 
                    break;
                case 2: 
                    cadastrarTrator(); 
                    break;
                case 3: 
                    consultarSaudeAnimais(); 
                    break;
                case 4: 
                    listarTratores(); 
                    break;
                case 5: 
                    realizarColheita(); 
                    break;
                case 6: 
                    ordenharVacas(); 
                    break;
                case 7: 
                    coletarOvos();
                    break;
                case 8: 
                    tratarAnimal(); 
                    break;
                case 9: 
                    reportarProblema(); 
                    break;
                case 10: 
                    realizarManutencao(); 
                    break;
                case 11: 
                    verFilaManutencao(); 
                    break;
                case 12: 
                    consultarEstoque(); 
                    break;
                case 0: 
                    System.out.println("Saindo da aba operacional..."); 
                    break;
                default: 
                    System.out.println("Opcao invalida.");
            }
        } catch (FazendaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void cadastrarAnimal() {
        System.out.println("Tipo 1 -> Vaca\nTipo 2 -> Galinha");
        System.out.print("Escolha o tipo: ");
        int tipo = Scanner.nextInt();
        Scanner.nextLine();

        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo invalido.");
            return;
        }

        System.out.print("Nome: ");
        String nome = Scanner.nextLine();
        System.out.print("Peso (jg): ");
        double peso = Scanner.nextDouble();
        System.out.print("Idade (anos): ");
        int idade = Scanner.nextInt();
        System.out.print("Preco de venda (R$): ");
        double preco = Scanner.nextDouble();

        Animal animal;

        if (tipo == 1) {
            System.out.print("Litros por ordenha: ");
            double litros = Scanner.nextDouble();
            Scanner.nextLine();
            animal = new Vaca(nome, peso, idade, preco, litros);
        } else {
            System.out.print("Ovos por coleta: ");
            int ovos = Scanner.nextInt();
            Scanner.nextLine();
            animal = new Galinha(nome, peso, idade, preco, ovos);
        }
        fazenda.getAnimal().adicionar(animal);
        System.out.println("Cadastrado: " + animal);
    }

    private static void cadastrarTrator() {
        System.out.print("Modelo do trator: ");
        String modelo = Scanner.nextLine();
        System.out.print("Ano: ");
        int ano = Scanner.nextInt();
        Scanner.nextLine();
        System.out.print("Valor (R$): ");
        double preco = Scanner.nextDouble();
        Scanner.nextLine();

        Trator trator = new Trator(modelo, ano, preco);
        fazenda.getTratores().adicionar(trator);
        System.out.println("Cadastrado: " + trator);
    }

    private static void consultarSaudeAnimais() {
        List<Animal> a = fazenda.getAnimal().listarTodos();
        if(a.isEmpty()) {
            System.out.println("Nenhum animal cadastrado.");
            return;
        }
        int animaisDoentes = 0;

        System.out.println("Animais: ");
        for(Animal t : a) {
            if(t.estaDoente()) {
                System.out.println(t);
                animaisDoentes++;
            }
        }
        System.out.println(animaisDoentes + " quandtidade de animal(is) doente(s) de: " + a.size() + ".");
    }

    private static void listarTratores() {
        List<Trator> trator = fazenda.getTratores().listarTodos();
        if(trator.isEmpty()) {
            System.out.println("Nao tem nenhum trator na fazenda.");
            return;
        }
        System.out.println("Tratores:");
        for(Trator t : trator) {
            System.out.println(t);
        }
    }

    private static void realizarColheita() throws FazendaException {
        listarFuncionarios();
        Funcionario f = escolherFuncionario("Cadastro do agricultor: ");

        if(!(f instanceof Agricultor)) {
            System.out.println(f.getNome() + " nao e agricultor.");
            return;
        }
        Agricultor agricultor = (Agricultor) f;
        
        listarTratores();
        Trator trator = null;
        System.out.print("Modelo do trator: ");
        String modelo = Scanner.nextLine();
        for(Trator t : fazenda.getTratores().listarTodos()) {
            if(t.getModelo().equalsIgnoreCase(modelo)) {
                trator = t;
                break;
            }
        }
        if (trator == null) {
        throw new ItemNaoEncontradoException("Trator nao encontrado.");
        }

        Saca saca = agricultor.colher(trator);
        fazenda.armazenarProduto(saca);
        System.out.println("Colheita feita: " + saca.getQuantidade() + " x " + saca.getNome() + " guardadas no estoque.");

        if (trator.estaQuebrado()) {
            System.out.println("Atencao: o trator " + trator.getModelo() + " quebrou durante a colheita. Reporte o problema.");
        }
    }

    private static void ordenharVacas() {
        int totalLitros = 0;
        int vacas = 0;

        for(Animal a : fazenda.getAnimal().listarTodos()) {
            if(a instanceof Vaca) {
                Vaca vaca = (Vaca) a;
                vacas++;
                try {
                    Leite leite = vaca.ordenhar();
                    int litros = leite.getQuantidade();
                    fazenda.armazenarProduto(leite);
                    totalLitros += litros;
                    System.out.print("  " + vaca.getNome() + ": " + litros + " L");
                    if (vaca.estaDoente()) {
                        System.out.print(" (atingiu o limite de producao e ficou doente)\n");
                    }
                } catch (AnimalDoenteException e) {
                    System.out.println("  " + e.getMessage());
                }
            }
        }
        if (vacas == 0) {
            System.out.println("Nenhuma vaca cadastrada.");
        } else {
            System.out.println("Total adicionado ao estoque: " + totalLitros + " litros de leite.");
        }
    }

    private static void coletarOvos() {
        int totalOvos = 0;
        int galinhas = 0;

        for (Animal a : fazenda.getAnimal().listarTodos()) {
            if (a instanceof Galinha) {
                Galinha galinha = (Galinha) a;
                galinhas++;
                try {
                    Ovo ovos = galinha.botarOvo();
                    int quantidade = ovos.getQuantidade();
                    fazenda.armazenarProduto(ovos);
                    totalOvos += quantidade;
                    System.out.print("  " + galinha.getNome() + ": " + quantidade + " ovos");
                    if (galinha.estaDoente()) {
                        System.out.print(" (atingiu o limite de producao e ficou doente)");
                    }
                    System.out.println();
                } catch (AnimalDoenteException e) {
                    System.out.println("  " + e.getMessage());
                }
            }
        }
        if (galinhas == 0) {
            System.out.println("Nenhuma galinha cadastrada.");
        } else {
            System.out.println("Total adicionado ao estoque: " + totalOvos + " ovos.");
        }
    }

    private static void tratarAnimal() throws ItemNaoEncontradoException {
        listarFuncionarios();
        Funcionario f = escolherFuncionario("Cadastro do veterinario: ");
        if (!(f instanceof Veterinario)) {
            System.out.println(f.getNome() + " nao e veterinario.");
            return;
        }
        Veterinario veterinario = (Veterinario) f;
        consultarSaudeAnimais();

        Animal animal = null;
        System.out.print("Nome do animal: ");
        String escolhido = Scanner.nextLine();
        for(Animal a : fazenda.getAnimal().listarTodos()) {
            if(a.getNome().equalsIgnoreCase(escolhido)) {
                animal = a;
                break;
            }
        }
        if (animal == null) {
        throw new ItemNaoEncontradoException("Animal nao encontrado.");
        }
        if (!animal.estaDoente()) {
            System.out.println(animal.getNome() + " esta saudavel e nao precisa de tratamento.");
            return;
        }
        veterinario.tratar(animal);
        System.out.println(animal.getNome() + " foi tratado por " + veterinario.getNome() + " e pode voltar a produzir.");
    }

    private static void reportarProblema() throws ItemNaoEncontradoException {
        listarTratores();
        Trator trator = null;
        System.out.print("Modelo do trator: ");
        String modelo = Scanner.nextLine();
        for(Trator t : fazenda.getTratores().listarTodos()) {
            if(t.getModelo().equalsIgnoreCase(modelo)) {
                trator = t;
                break;
            }
        }
        if (trator == null) {
        throw new ItemNaoEncontradoException("Animal nao encontrado.");
        }
        System.out.print("Descricao do problema: ");
        String descricao = Scanner.nextLine();
        System.out.print("Prioridade (1 = baixa.... 5 = urgente): ");
        int prioridade = Scanner.nextInt();
        if (prioridade < 1 || prioridade > 5) {
            System.out.println("Prioridade invalida.");
            return;
        }
        fazenda.reportarProblema(new ProblemaTecnico(trator, descricao, prioridade));
        System.out.println("Problema adicionado a fila de manutencao.");
    }

    private static void realizarManutencao() throws FazendaException {
        List<ProblemaTecnico> pendentes = fazenda.getProblemasTecnicos();
        if (pendentes.isEmpty()) {
            System.out.println("Nenhum problema na fila de manutencao.");
            return;
        }
        listarFuncionarios();
        Funcionario f = escolherFuncionario("Cadastro do mecanico: ");
        if (!(f instanceof Mecanico)) {
            System.out.println(f.getNome() + " nao e mecanico.");
            return;
        }

        ProblemaTecnico proximo = pendentes.get(0);
        fazenda.atenderProximoReparo((Mecanico) f);
        System.out.println("Resolvido: " + proximo);
        System.out.println("Situacao atual: " + proximo.getTrator());
    }

    private static void verFilaManutencao() {
        List<ProblemaTecnico> p = fazenda.getProblemasTecnicos();
        if (p.isEmpty()) {
            System.out.println("Fila de manutencao vazia.");
            return;
        }
        System.out.println("Ver fila de manutencao (primeiro = proximo a ser atendido):");
        for(ProblemaTecnico pendente : p) {
            System.out.println(pendente);
        }
    }

    private static void consultarEstoque() {
        List<Produto> produtos = fazenda.getEstoque().listarTodos();
        if (produtos.isEmpty()) {
            System.out.println("Estoque vazio.");
            return;
        }
        
        System.out.println("Produtos no estoque:");
        for(Produto p : produtos) {
            System.out.println(p);
        }
    }

    //Auxiliares

    private static void listarFuncionarios() {
        System.out.println("Funcionarios:");
        for(Funcionario f : fazenda.getFuncionarios().listarTodos()) {
            System.out.println(f);
        }
    }

    private static Funcionario escolherFuncionario(String mensagem) throws ItemNaoEncontradoException {
        System.out.print(mensagem);
        int num = Scanner.nextInt();
        Funcionario f = null;
        for(Funcionario t : fazenda.getFuncionarios().listarTodos()) {
            if(num == t.getCadastro()) {
                f = t;
                break;
            }
        }
        Scanner.nextLine();
        return f;
    }

}
