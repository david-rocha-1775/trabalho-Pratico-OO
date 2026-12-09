package controlegastos.servico;

import controlegastos.modelo.Conta;
import controlegastos.modelo.Transacao;
import java.math.BigDecimal;

public final class GeradorExtrato {
    private GeradorExtrato() {}

    // Monta o extrato textual da conta com todas as transações e o saldo acumulado em cada linha.
    public static String gerar(Conta conta) {
        StringBuilder extrato = new StringBuilder();
        extrato.append("=".repeat(118)).append(System.lineSeparator());
        extrato.append("EXTRATO - ").append(conta.getTitular().getNome())
                .append(System.lineSeparator());
        extrato.append("=".repeat(118)).append(System.lineSeparator());
        extrato.append(String.format("%-5s %-12s %-10s %-24s %-20s %15s %15s%n",
                "ID", "DATA", "TIPO", "NOME", "CATEGORIA", "VALOR", "SALDO"));
        extrato.append("-".repeat(118)).append(System.lineSeparator());

        BigDecimal saldoAcumulado = BigDecimal.ZERO;
        for (Transacao transacao : conta.listarTransacoes()) {
            saldoAcumulado = saldoAcumulado.add(transacao.efeitoNoSaldo());
            extrato.append(String.format("%-5d %-12s %-10s %-24s %-20s %15s %15s%n",
                    transacao.getId(),
                    transacao.getData(),
                    transacao.getTipo(),
                    transacao.getNome(),
                    transacao.getCategoria().getDescricao(),
                    FormatadorMonetario.formatarComSinal(transacao.efeitoNoSaldo()),
                    FormatadorMonetario.formatar(saldoAcumulado)));
            extrato.append("      Descrição: ")
                    .append(transacao.getDescricao())
                    .append(System.lineSeparator());
        }

        extrato.append("-".repeat(118)).append(System.lineSeparator());
        extrato.append("SALDO FINAL: ")
                .append(FormatadorMonetario.formatar(conta.getSaldo()))
                .append(System.lineSeparator());
        extrato.append("=".repeat(118)).append(System.lineSeparator());
        return extrato.toString();
    }
}
