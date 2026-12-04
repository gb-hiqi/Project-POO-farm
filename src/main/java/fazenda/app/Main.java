package fazenda.app;

import fazenda.connection.Fazenda;
import fazenda.data.BancoDados;
import fazenda.exception.FazendaException;
import fazenda.util.Teclado;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = Teclado.SCANNER;

    public static void main(String[] args) {
        System.out.println("========== SISTEMA FAZENDA DA TIA JOANA ==========");

        // Uma fazenda so, compartilhada por todos os modulos, carregada uma unica vez
        Fazenda fazenda = new Fazenda(10000000.0);
        try {
            BancoDados.carregarTudo(fazenda);
        } catch (FazendaException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
            return;
        }

        int opcao;
        do {
            mostrarMenuPrincipal();
            opcao = lerOpcao("Escolha qual modulo deseja entrar: ");

            switch (opcao) {
                case 1:
                    AppOperacional.iniciar(fazenda);
                    break;
                case 2:
                    AppComercio.iniciar(fazenda);
                    break;
                case 3:
                    AppInspetor.iniciar(fazenda);
                    break;
                case 4:
                    AppRH.iniciar(fazenda);
                    break;
                case 0:
                    System.out.println("Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opcao invalida. Tente novamente.");
            }
        } while (opcao != 0);
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n--- Menu Principal ---");
        System.out.println("1. Modulo Operacional (AppOperacional)");
        System.out.println("2. Modulo Comercial (AppComercio)");
        System.out.println("3. Modulo de Reflexao (AppInspetor)");
        System.out.println("4. Modulo de Recursos Humanos (AppRH)");
        System.out.println("0. Sair");
    }

    private static int lerOpcao(String mensagem) {
        System.out.print(mensagem);
        if (!scanner.hasNextLine()) {
            return 0;
        }
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
