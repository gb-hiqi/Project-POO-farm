package fazenda.app;

import fazenda.connection.*;
import fazenda.data.*;
import fazenda.model.Trator;
import fazenda.model.animals.*;
import fazenda.exception.FazendaException;

import java.util.Scanner;
import java.util.List;


public class MainOperacional {
    private static Fazenda fazenda = new Fazenda(10000000.0);
    private static Scanner Scanner = new Scanner(System.in);

    public static void main(String[] args) {
         try {
        BancoDados.carregarComercio(fazenda);
    } catch (FazendaException e) {
        System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
        return;
    }
    }

    private void mostrarMenu() {
        System.out.println("\n1. Cadastrar animal");
        System.out.println("2. Listar trator");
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

    private void executar(int opcao) {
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

    private static void realizarColheita() {

    }

    private static void ordenharVacas() {

    }

    private static void coletarOvos() {
        
    }

    private static void tratarAnimal() {

    }

    private static void reportarProblema() {

    }

    private static void realizarManutencao() {

    }

    private static void verFilaManutencao() {

    }

    private static void consultarEstoque() {

    }
}
