package paa;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

/**
 * Grafo simples não direcionado com vértices 0..n-1, imutável depois de construído.
 *
 * <p>Guarda duas representações da mesma adjacência: listas de vizinhos, para percorrer
 * a vizinhança em O(grau), e um {@link BitSet} por vértice, para testar adjacência em O(1).
 * Laços e arestas repetidas são rejeitados ou ignorados na construção, para que o grau de
 * cada vértice seja exatamente o tamanho da sua lista.
 */
public final class Grafo {

    private final int n;
    private final int m;
    private final int[][] vizinhos;
    private final BitSet[] adjacencia;

    private Grafo(int n, int m, int[][] vizinhos, BitSet[] adjacencia) {
        this.n = n;
        this.m = m;
        this.vizinhos = vizinhos;
        this.adjacencia = adjacencia;
    }

    public int vertices() {
        return n;
    }

    public int arestas() {
        return m;
    }

    public int grau(int v) {
        return vizinhos[v].length;
    }

    /** Vizinhos de v. O vetor devolvido é interno: não deve ser alterado. */
    public int[] vizinhos(int v) {
        return vizinhos[v];
    }

    public boolean adjacentes(int u, int v) {
        return adjacencia[u].get(v);
    }

    public int grauMaximo() {
        int maximo = 0;
        for (int v = 0; v < n; v++) {
            maximo = Math.max(maximo, grau(v));
        }
        return maximo;
    }

    /** Densidade m / (n(n-1)/2); 0 para grafos com menos de 2 vértices. */
    public double densidade() {
        return n < 2 ? 0 : m / (n * (n - 1) / 2.0);
    }

    public static Construtor construtor(int n) {
        return new Construtor(n);
    }

    /** Acumula arestas e produz o {@link Grafo}. Arestas repetidas são contadas uma vez só. */
    public static final class Construtor {

        private final int n;
        private final BitSet[] adjacencia;
        private int m;

        private Construtor(int n) {
            if (n < 0) {
                throw new IllegalArgumentException("número de vértices negativo: " + n);
            }
            this.n = n;
            this.adjacencia = new BitSet[n];
            for (int v = 0; v < n; v++) {
                adjacencia[v] = new BitSet(n);
            }
        }

        public Construtor aresta(int u, int v) {
            if (u < 0 || u >= n || v < 0 || v >= n) {
                throw new IllegalArgumentException("aresta (" + u + ", " + v + ") fora de 0.." + (n - 1));
            }
            if (u == v) {
                throw new IllegalArgumentException("laço no vértice " + u + ": grafos com laço não admitem coloração própria");
            }
            if (!adjacencia[u].get(v)) {
                adjacencia[u].set(v);
                adjacencia[v].set(u);
                m++;
            }
            return this;
        }

        public Grafo construir() {
            int[][] vizinhos = new int[n][];
            for (int v = 0; v < n; v++) {
                vizinhos[v] = adjacencia[v].stream().toArray();
            }
            BitSet[] copia = new BitSet[n];
            for (int v = 0; v < n; v++) {
                copia[v] = (BitSet) adjacencia[v].clone();
            }
            return new Grafo(n, m, vizinhos, copia);
        }
    }

    /** Lista de arestas (u, v) com u &lt; v, em ordem crescente. Usada pelos testes e pelo leitor DIMACS. */
    public List<int[]> listaDeArestas() {
        List<int[]> lista = new ArrayList<>(m);
        for (int u = 0; u < n; u++) {
            for (int v : vizinhos[u]) {
                if (u < v) {
                    lista.add(new int[] {u, v});
                }
            }
        }
        return lista;
    }
}
