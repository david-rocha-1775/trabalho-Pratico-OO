package controlegastos.servico;

public final class GeradorIdentificador {
    private static long proximoId = 1;

    private GeradorIdentificador() {}

    // Gera o próximo identificador sequencial de forma thread-safe.
    public static synchronized long proximo() { return proximoId++; }
}
