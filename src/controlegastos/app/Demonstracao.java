package controlegastos.app;

import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.ControleGastosException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.SaldoInsuficienteException;
import controlegastos.excecoes.ValorInvalidoException;
import controlegastos.modelo.Categoria;
import controlegastos.modelo.Conta;
import controlegastos.modelo.Despesa;
import controlegastos.modelo.Receita;
import controlegastos.modelo.Titular;
import controlegastos.modelo.Transacao;
import controlegastos.servico.FormatadorMonetario;
import controlegastos.servico.GeradorExtrato;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public final class Demonstracao {
    private static final BigDecimal SALDO_FINAL_ESPERADO = new BigDecimal("2499.60");

    private Demonstracao() {}

    // Executa o roteiro fixo da demonstração obrigatória: insere, atualiza e remove transações, testando saldo e exceções.
    public static Conta executar(Scanner entrada) {
        Conta conta = new Conta(new Titular("Maria Souza"));
        System.out.println("=== DEMONSTRAÇÃO OBRIGATÓRIA ===");
        System.out.println("Pressione Enter antes de cada passo para acompanhar o roteiro.");

        pausar(entrada, "Inserir transação 1: receita de R$ 3.500,00 (Salários).");
        registrar(conta, new Receita(
                "Empresa Alfa Ltda.", "Salário de outubro", new BigDecimal("3500.00"),
                LocalDate.of(2026, 10, 1), Categoria.SALARIOS));
        mostrarSaldo(conta);

        pausar(entrada, "Inserir transação 2: despesa de R$ 180,50 (Luz).");
        registrar(conta, new Despesa(
                "Companhia de Energia", "Conta de luz de outubro", new BigDecimal("180.50"),
                LocalDate.of(2026, 10, 2), Categoria.LUZ));
        mostrarSaldo(conta);

        pausar(entrada, "Inserir transação 3: despesa de R$ 650,00 (Alimentação).");
        registrar(conta, new Despesa(
                "Supermercado Bom Preço", "Compras de outubro", new BigDecimal("650.00"),
                LocalDate.of(2026, 10, 3), Categoria.ALIMENTACAO));
        mostrarSaldo(conta);

        pausar(entrada, "Inserir transação 4: receita de R$ 800,00 (Honorários).");
        registrar(conta, new Receita(
                "João Silva (cliente)", "Pagamento de honorários", new BigDecimal("800.00"),
                LocalDate.of(2026, 10, 4), Categoria.HONORARIOS));
        mostrarSaldo(conta);

        pausar(entrada, "Inserir transação 5: despesa de R$ 119,90 (Comunicações).");
        registrar(conta, new Despesa(
                "Operadora Conecta", "Conta de telefone", new BigDecimal("119.90"),
                LocalDate.of(2026, 10, 5), Categoria.COMUNICACOES));
        mostrarSaldo(conta);

        pausar(entrada, "Exibir o extrato após as cinco inserções.");
        System.out.print(GeradorExtrato.gerar(conta));

        pausar(entrada, "Atualizar a transação 3 de R$ 650,00 para R$ 700,00.");
        executarComSucesso("atualizar a transação 3", () -> conta.atualizar(3, new Despesa(
                "Supermercado Bom Preço", "Compras de outubro (valor corrigido)", new BigDecimal("700.00"),
                LocalDate.of(2026, 10, 3), Categoria.ALIMENTACAO)));
        mostrarSaldo(conta);

        pausar(entrada, "Remover a transação 4 (receita de R$ 800,00).");
        executarComSucesso("remover a transação 4", () -> conta.remover(4));
        mostrarSaldo(conta);

        pausar(entrada, "Exibir o extrato após a atualização e a remoção.");
        System.out.print(GeradorExtrato.gerar(conta));

        executarExcecoes(entrada, conta);
        pausar(entrada, "Conferir o saldo final esperado de R$ 2.499,60.");
        conferirSaldoFinal(conta);
        pausar(entrada, "Abrir o menu interativo usando esta mesma conta.");
        System.out.println("A demonstração terminou. O menu continuará usando esta mesma conta.");
        return conta;
    }

    // Pausa o roteiro aguardando o usuário pressionar Enter antes do próximo passo.
    private static void pausar(Scanner entrada, String proximaAcao) {
        System.out.println();
        System.out.println(proximaAcao);
        System.out.print("Pressione Enter para continuar...");
        if (!entrada.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        entrada.nextLine();
    }

    // Imprime o saldo atual formatado.
    private static void mostrarSaldo(Conta conta) {
        System.out.println("Saldo após a operação: " + FormatadorMonetario.formatar(conta.getSaldo()));
    }

    // Insere a transação na conta e confirma o registro no console.
    private static void registrar(Conta conta, Transacao transacao) {
        executarComSucesso("registrar uma transação", () -> conta.inserir(transacao));
        System.out.println("Transação " + transacao.getId() + " registrada.");
    }

    // Executa uma operação que deveria ter sucesso; converte falha inesperada em erro fatal da demonstração.
    private static void executarComSucesso(String operacao, Operacao acao) {
        try {
            acao.executar();
        } catch (ControleGastosException exception) {
            throw new IllegalStateException("Falha ao " + operacao + " na demonstração.", exception);
        }
    }

    // Executa os sete casos (E1 a E7) que devem lançar cada tipo de exceção de domínio.
    private static void executarExcecoes(Scanner entrada, Conta conta) {
        System.out.println("=== SITUAÇÕES DE EXCEÇÃO (E1 a E7) ===");

        esperarExcecao(entrada, conta, "E1",
                "inserir despesa de R$ 5.000,00, maior que o saldo disponível",
                SaldoInsuficienteException.class, () ->
                conta.inserir(new Despesa(
                        "Concessionária Veloz", "Despesa acima do saldo", new BigDecimal("5000.00"),
                        LocalDate.of(2026, 10, 6), Categoria.TRANSPORTE)));

        esperarExcecao(entrada, conta, "E2",
                "inserir despesa com valor negativo de R$ -50,00",
                ValorInvalidoException.class, () ->
                conta.inserir(new Despesa(
                        "Padaria Pão Quente", "Valor negativo", new BigDecimal("-50.00"),
                        LocalDate.of(2026, 10, 6), Categoria.ALIMENTACAO)));

        esperarExcecao(entrada, conta, "E3",
                "inserir despesa com nome vazio",
                NomeInvalidoOuNuloException.class, () ->
                conta.inserir(new Despesa(
                        "", "Compra", new BigDecimal("20.00"),
                        LocalDate.of(2026, 10, 6), Categoria.ALIMENTACAO)));

        esperarExcecao(entrada, conta, "E4",
                "inserir despesa sem categoria",
                CategoriaNaoDefinidaException.class, () ->
                conta.inserir(new Despesa(
                        "Farmácia Vida", "Medicamentos", new BigDecimal("40.00"),
                        LocalDate.of(2026, 10, 6), null)));

        esperarExcecao(entrada, conta, "E5",
                "inserir receita usando a categoria de despesa Luz",
                CategoriaNaoDefinidaException.class, () ->
                conta.inserir(new Receita(
                        "Empresa Alfa Ltda.", "Categoria incompatível", new BigDecimal("40.00"),
                        LocalDate.of(2026, 10, 6), Categoria.LUZ)));

        esperarExcecao(entrada, conta, "E6",
                "remover a receita de R$ 3.500,00, o que deixaria o saldo negativo",
                SaldoInsuficienteException.class, () -> conta.remover(1));

        esperarExcecao(entrada, conta, "E7",
                "atualizar a despesa de R$ 180,50 para R$ 9.000,00, deixando o saldo negativo",
                SaldoInsuficienteException.class, () ->
                conta.atualizar(2, new Despesa(
                        "Companhia de Energia", "Atualização acima do saldo", new BigDecimal("9000.00"),
                        LocalDate.of(2026, 10, 2), Categoria.LUZ)));
    }

    // Executa uma operação esperando que ela lance a exceção indicada, confirmando que a conta ficou inalterada.
    private static void esperarExcecao(
            Scanner entrada,
            Conta conta,
            String caso,
            String descricao,
            Class<? extends ControleGastosException> excecaoEsperada,
            Operacao operacao) {
        pausar(entrada, caso + ": " + descricao + ". Exceção esperada: "
                + excecaoEsperada.getSimpleName() + ".");
        BigDecimal saldoAnterior = conta.getSaldo();
        List<Transacao> transacoesAnteriores = conta.listarTransacoes();

        try {
            operacao.executar();
        } catch (ControleGastosException exception) {
            if (!excecaoEsperada.isInstance(exception)) {
                throw new IllegalStateException(
                        caso + " lançou " + exception.getClass().getSimpleName()
                                + ", mas era esperada " + excecaoEsperada.getSimpleName() + ".",
                        exception);
            }
            System.out.println(caso + " capturada: " + exception.getClass().getSimpleName()
                    + " - " + exception.getMessage());
            if (conta.getSaldo().compareTo(saldoAnterior) != 0
                    || !conta.listarTransacoes().equals(transacoesAnteriores)) {
                throw new IllegalStateException(caso + " alterou a conta após a operação recusada.");
            }
            System.out.println(caso + ": conta permaneceu inalterada.");
            return;
        }

        throw new IllegalStateException(
                caso + " não lançou a exceção esperada: " + excecaoEsperada.getSimpleName() + ".");
    }

    // Compara o saldo final obtido com o valor esperado da demonstração.
    private static void conferirSaldoFinal(Conta conta) {
        System.out.println("=== CONFERÊNCIA DO SALDO FINAL ===");
        System.out.println("Esperado: " + FormatadorMonetario.formatar(SALDO_FINAL_ESPERADO));
        System.out.println("Obtido:   " + FormatadorMonetario.formatar(conta.getSaldo()));
        if (conta.getSaldo().compareTo(SALDO_FINAL_ESPERADO) != 0) {
            throw new IllegalStateException("O saldo final da demonstração não corresponde ao esperado.");
        }
        System.out.println("Conferência aprovada.");
    }

    @FunctionalInterface
    private interface Operacao {
        void executar() throws ControleGastosException;
    }
}
