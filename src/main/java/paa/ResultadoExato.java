package paa;

/**
 * Resultado do {@link BranchAndBound}.
 *
 * <p>Se {@link #otimo()} for verdadeiro, a busca terminou e {@code melhor} usa exatamente
 * χ(G) cores. Se o prazo estourou, {@code melhor} é a melhor coloração encontrada até ali
 * e χ(G) está entre {@code limitanteInferior} e o número de cores de {@code melhor}.
 */
public final class ResultadoExato {

    private final Coloracao melhor;
    private final int limitanteInferior;
    private final long nos;
    private final boolean otimo;

    ResultadoExato(Coloracao melhor, int limitanteInferior, long nos, boolean otimo) {
        this.melhor = melhor;
        this.limitanteInferior = limitanteInferior;
        this.nos = nos;
        this.otimo = otimo;
    }

    public Coloracao melhor() {
        return melhor;
    }

    /** Número de cores da melhor coloração: χ(G) se a busca terminou, senão um limitante superior. */
    public int numeroDeCores() {
        return melhor.numeroDeCores();
    }

    /** Tamanho da clique gulosa, ou χ(G) se a busca terminou. */
    public int limitanteInferior() {
        return limitanteInferior;
    }

    /** Colorações parciais visitadas pela busca. Zero quando DSATUR e clique já coincidem. */
    public long nos() {
        return nos;
    }

    public boolean otimo() {
        return otimo;
    }
}
