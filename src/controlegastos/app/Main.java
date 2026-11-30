package controlegastos.app;

import controlegastos.modelo.Conta;
import controlegastos.modelo.Titular;
import java.util.Scanner;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        Titular titular = solicitarTitular(entrada);
        if (titular == null) {
            System.out.println("Entrada encerrada. Programa finalizado.");
            return;
        }

        Conta conta = new Conta(titular);
        new MenuConsole(entrada, conta).executar();
    }

    private static Titular solicitarTitular(Scanner entrada) {
        while (true) {
            System.out.print("Nome do titular da conta: ");
            if (!entrada.hasNextLine()) {
                return null;
            }

            try {
                return new Titular(entrada.nextLine());
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }
}
