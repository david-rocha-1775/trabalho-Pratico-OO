package controlegastos.servico;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class FormatadorMonetario {
    private static final Locale LOCALE_BRASIL = Locale.forLanguageTag("pt-BR");

    private FormatadorMonetario() {}

    // Formata o valor em reais conforme o padrão monetário brasileiro.
    public static String formatar(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(LOCALE_BRASIL).format(valor);
    }

    // Formata o valor com sinal explícito de + ou - conforme ele seja positivo ou negativo.
    public static String formatarComSinal(BigDecimal valor) {
        if (valor.signum() > 0) {
            return "+ " + formatar(valor);
        }
        if (valor.signum() < 0) {
            return "- " + formatar(valor.abs());
        }
        return formatar(valor);
    }
}
