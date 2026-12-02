package paa;

import java.util.Random;

/**
 * Grafos aleatórios G(n, p) (Gilbert, 1959; Erdős e Rényi, 1959): cada um dos n(n-1)/2 pares
 * de vértices vira aresta, de forma independente, com probabilidade p.
 *
 * <p>A geração é determinística: a mesma tripla (n, p, semente) produz sempre o mesmo grafo,
 * porque os pares são sorteados numa ordem fixa com {@link Random}, cujo algoritmo é
 * especificado pela documentação da plataforma Java e não muda entre versões da JVM.
 */
public final class Gerador {

    private Gerador() {
    }

    public static Grafo aleatorio(int n, double p, long semente) {
        if (p < 0 || p > 1) {
            throw new IllegalArgumentException("probabilidade fora de [0, 1]: " + p);
        }
        Random aleatorio = new Random(semente);
        Grafo.Construtor construtor = Grafo.construtor(n);
        for (int u = 0; u < n; u++) {
            for (int v = u + 1; v < n; v++) {
                if (aleatorio.nextDouble() < p) {
                    construtor.aresta(u, v);
                }
            }
        }
        return construtor.construir();
    }

    /**
     * Semente da i-ésima instância de G(n, p) nos experimentos. Cada combinação (n, p, i) tem
     * a sua, e a fórmula fica no CSV para que qualquer instância possa ser regerada.
     */
    public static long semente(int n, double p, int instancia) {
        return 1_000_000L * n + 1_000L * Math.round(p * 100) + instancia;
    }
}
