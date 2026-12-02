package paa;

/**
 * Ponto de entrada dos experimentos: comparacao, crescimento, referencia ou tudo.
 *
 * <p>A recursão do branch-and-bound tem profundidade no máximo n (um nível por vértice), e
 * n &lt;= 100 nos experimentos, então a pilha padrão da JVM basta.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        String experimento = args.length > 0 ? args[0] : "";
        switch (experimento) {
            case "comparacao":
                Experimentos.comparacao();
                break;
            case "crescimento":
                Experimentos.crescimento();
                break;
            case "referencia":
                Experimentos.referencia();
                break;
            case "tudo":
                Experimentos.referencia();
                Experimentos.crescimento();
                Experimentos.comparacao();
                break;
            default:
                System.err.println("uso: paa.Main comparacao | crescimento | referencia | tudo");
                System.exit(2);
        }
    }
}
