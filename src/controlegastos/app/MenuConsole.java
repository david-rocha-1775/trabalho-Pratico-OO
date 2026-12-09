package controlegastos.app;

import controlegastos.excecoes.ControleGastosException;
import controlegastos.modelo.Categoria;
import controlegastos.modelo.Conta;
import controlegastos.modelo.Despesa;
import controlegastos.modelo.Receita;
import controlegastos.modelo.Titular;
import controlegastos.modelo.TipoCategoria;
import controlegastos.modelo.Transacao;
import controlegastos.servico.FormatadorMonetario;
import controlegastos.servico.GeradorExtrato;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public final class MenuConsole {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Scanner entrada;
    private Conta conta;

    public MenuConsole(Scanner entrada, Conta conta) {
        this.entrada = entrada;
        this.conta = conta;
    }

    // Laço principal do menu: lê a opção escolhida e despacha para a operação correspondente até o usuário sair.
    public void executar() {
        try {
            boolean executando = true;
            while (executando) {
                exibirOpcoes();
                switch (lerInteiro("Escolha uma opção: ")) {
                    case 0:
                        executando = false;
                        System.out.println("Programa encerrado.");
                        break;
                    case 1:
                        executarComTratamento(this::registrarTransacao);
                        break;
                    case 2:
                        executarComTratamento(this::atualizarTransacao);
                        break;
                    case 3:
                        executarComTratamento(this::removerTransacao);
                        break;
                    case 4:
                        mostrarSaldo();
                        break;
                    case 5:
                        mostrarExtrato();
                        break;
                    case 6:
                        usarNovaConta();
                        break;
                    default:
                        System.out.println("Opção inexistente. Escolha uma opção do menu.");
                }
            }
        } catch (EntradaEncerradaException exception) {
            System.out.println();
            System.out.println("Entrada encerrada. Programa finalizado.");
        }
    }

    // Imprime as opções do menu.
    private void exibirOpcoes() {
        System.out.println();
        System.out.println("=== CONTROLE DE GASTOS ===");
        System.out.println("1. Registrar transação");
        System.out.println("2. Atualizar transação");
        System.out.println("3. Remover transação");
        System.out.println("4. Consultar saldo");
        System.out.println("5. Exibir extrato");
        System.out.println("6. Usar nova conta");
        System.out.println("0. Sair");
    }

    // Lê os dados de uma nova transação e a insere na conta.
    private void registrarTransacao() throws ControleGastosException {
        Transacao transacao = lerTransacao(selecionarTipo());
        conta.inserir(transacao);
        System.out.println("Transação registrada com ID " + transacao.getId() + ".");
    }

    // Lê um ID existente e novos dados, e atualiza a transação correspondente.
    private void atualizarTransacao() throws ControleGastosException {
        long id = lerLong("ID da transação a atualizar: ");
        Transacao existente = conta.listarTransacoes().stream()
                .filter(transacao -> transacao.getId() == id)
                .findFirst()
                .orElse(null);
        if (existente == null) {
            System.out.println("Transação não encontrada: " + id);
            return;
        }

        System.out.println("Informe os novos dados da transação.");
        Transacao atualizada = lerTransacao(selecionarTipo());
        conta.atualizar(id, atualizada);
        System.out.println("Transação " + id + " atualizada.");
    }

    // Lê um ID e remove a transação correspondente.
    private void removerTransacao() throws ControleGastosException {
        long id = lerLong("ID da transação a remover: ");
        conta.remover(id);
        System.out.println("Transação " + id + " removida.");
    }

    // Imprime o saldo atual.
    private void mostrarSaldo() {
        System.out.println("Saldo atual: " + FormatadorMonetario.formatar(conta.getSaldo()));
    }

    // Imprime o extrato da conta.
    private void mostrarExtrato() {
        System.out.print(GeradorExtrato.gerar(conta));
    }

    // Cria e passa a usar uma nova conta, com titular informado pelo usuário.
    private void usarNovaConta() {
        while (true) {
            String nome = lerLinha("Nome do titular da nova conta: ");
            try {
                conta = new Conta(new Titular(nome));
                System.out.println("Nova conta criada para " + conta.getTitular().getNome()
                        + ". O saldo inicial é " + FormatadorMonetario.formatar(conta.getSaldo()) + ".");
                return;
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    // Lê do console os dados comuns a uma transação e cria uma Receita ou Despesa conforme o tipo.
    private Transacao lerTransacao(TipoCategoria tipo) {
        String nome = lerLinha("Nome da pessoa/estabelecimento: ");
        String descricao = lerLinha("Descrição: ");
        BigDecimal valor = lerValor("Valor (ex.: 125,50): ");
        LocalDate data = lerData("Data (dd/MM/aaaa): ");
        Categoria categoria = selecionarCategoria(tipo);

        if (tipo == TipoCategoria.RECEITA) {
            return new Receita(nome, descricao, valor, data, categoria);
        }
        return new Despesa(nome, descricao, valor, data, categoria);
    }

    // Lê do console a escolha entre Receita e Despesa.
    private TipoCategoria selecionarTipo() {
        while (true) {
            System.out.println("Tipo: 1. Receita  2. Despesa");
            int opcao = lerInteiro("Escolha o tipo: ");
            if (opcao == 1) {
                return TipoCategoria.RECEITA;
            }
            if (opcao == 2) {
                return TipoCategoria.DESPESA;
            }
            System.out.println("Tipo inválido. Escolha 1 ou 2.");
        }
    }

    // Lista e lê do console a categoria compatível com o tipo informado.
    private Categoria selecionarCategoria(TipoCategoria tipo) {
        List<Categoria> categorias = Arrays.stream(Categoria.values())
                .filter(categoria -> categoria.getTipo() == tipo)
                .toList();

        System.out.println("Categorias:");
        for (int indice = 0; indice < categorias.size(); indice++) {
            System.out.printf("%d. %s%n", indice + 1, categorias.get(indice).getDescricao());
        }

        while (true) {
            int opcao = lerInteiro("Escolha a categoria: ");
            if (opcao >= 1 && opcao <= categorias.size()) {
                return categorias.get(opcao - 1);
            }
            System.out.println("Categoria inválida. Escolha uma das opções exibidas.");
        }
    }

    // Lê e valida um valor monetário digitado pelo usuário, repetindo até ser válido.
    private BigDecimal lerValor(String prompt) {
        while (true) {
            String texto = lerLinha(prompt).trim();
            if (texto.contains(",") && texto.contains(".")) {
                System.out.println("Use apenas vírgula ou ponto como separador decimal, sem separador de milhar.");
                continue;
            }
            try {
                return new BigDecimal(texto.replace(',', '.'));
            } catch (NumberFormatException exception) {
                System.out.println("Valor inválido. Digite um número, por exemplo 125,50.");
            }
        }
    }

    // Lê e valida uma data digitada pelo usuário, repetindo até ser válida.
    private LocalDate lerData(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(lerLinha(prompt).trim(), FORMATO_DATA);
            } catch (DateTimeParseException exception) {
                System.out.println("Data inválida. Use o formato dd/MM/aaaa, por exemplo 05/10/2026.");
            }
        }
    }

    // Lê e valida um número inteiro digitado pelo usuário, repetindo até ser válido.
    private int lerInteiro(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(lerLinha(prompt).trim());
            } catch (NumberFormatException exception) {
                System.out.println("Opção inválida. Digite um número inteiro.");
            }
        }
    }

    // Lê e valida um número long digitado pelo usuário, repetindo até ser válido.
    private long lerLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(lerLinha(prompt).trim());
            } catch (NumberFormatException exception) {
                System.out.println("ID inválido. Digite um número inteiro.");
            }
        }
    }

    // Lê uma linha do console, lançando exceção se a entrada tiver terminado.
    private String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!entrada.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return entrada.nextLine();
    }

    // Executa uma operação do menu, exibindo a mensagem de erro se a conta recusar a operação.
    private void executarComTratamento(Operacao operacao) {
        try {
            operacao.executar();
        } catch (ControleGastosException exception) {
            System.out.println("Operação recusada: " + exception.getMessage());
        }
    }

    @FunctionalInterface
    private interface Operacao {
        void executar() throws ControleGastosException;
    }

}
