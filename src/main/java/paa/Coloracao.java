package paa;

import java.util.Arrays;

/**
 * Uma atribuição de cores 1..k aos vértices de um grafo. O vetor é copiado na construção,
 * então uma {@code Coloracao} não muda depois de criada.
 *
 * <p>Esta classe não garante que a coloração seja própria: quem confere isso é o
 * {@link Verificador}, que é justamente o verificador polinomial da versão de decisão.
 */
public final class Coloracao {

    private final int[] cores;
    private final int numeroDeCores;

    public Coloracao(int[] cores) {
        this.cores = cores.clone();
        int maior = 0;
        for (int cor : this.cores) {
            if (cor < 1) {
                throw new IllegalArgumentException("cor inválida " + cor + ": as cores começam em 1");
            }
            maior = Math.max(maior, cor);
        }
        this.numeroDeCores = maior;
    }

    /** Maior cor usada. Como as cores começam em 1 e são compactas nos algoritmos, é o número de cores. */
    public int numeroDeCores() {
        return numeroDeCores;
    }

    public int cor(int v) {
        return cores[v];
    }

    public int[] cores() {
        return cores.clone();
    }

    @Override
    public String toString() {
        return numeroDeCores + " cores " + Arrays.toString(cores);
    }
}
