package fazenda.app;

import java.util.Scanner;

public class MainMain {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("========== SISTEMA FAZENDA DA TIA JOANA ==========");

        int opcao;
        do {
            mostrarMenuPrincipal();
            opcao = lerOpcao("Escolha qual modulo deseja entrar: ");

            switch (opcao) {
                case 1:
                    MainOperacional.main(args);
                    break;
                case 2:
                    MainComercio.main(args);
                    break;
                case 3:
                    MainInspetor.main(args);
                    break;
                case 4:
                    MainRH.main(args);
                    break;
                case 0:
                    System.out.println("Encerrando o sistema...");
                    break;
                default:
                    System.out.println("Opcao invalida. Tente novamente.");
            }
        } while (opcao != 0);

        scanner.close();
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n--- Menu Principal ---");
        System.out.println("1. Modulo Operacional (MainOperacional)");
        System.out.println("2. Modulo Comercial (MainComercio)");
        System.out.println("3. Modulo de Reflexao (MainInspetor)");
        System.out.println("4. Modulo de Recursos Humanos (MainRH)");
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