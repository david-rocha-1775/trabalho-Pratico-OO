package controlegastos.app;

import controlegastos.modelo.Conta;
import java.util.Scanner;

public final class Main {
    private Main() {}

    // Ponto de entrada: executa a demonstração obrigatória e depois abre o menu interativo com a mesma conta.
    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        Conta conta;
        try {
            conta = Demonstracao.executar(entrada);
        } catch (EntradaEncerradaException exception) {
            System.out.println();
            System.out.println("Entrada encerrada. Programa finalizado.");
            return;
        }
        new MenuConsole(entrada, conta).executar();
    }
}
