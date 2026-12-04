package fazenda.util;

import java.util.Scanner;

// Um unico Scanner para o programa inteiro.
// Varios Scanners lendo o System.in ao mesmo tempo podem "roubar" a entrada um do outro,
// e fechar qualquer um deles fecha o System.in para todos.
public class Teclado {
    public static final Scanner SCANNER = new Scanner(System.in);

    private Teclado() {
    }
}
