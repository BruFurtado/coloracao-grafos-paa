package paa;

/**
 * Famílias de grafos com número cromático conhecido por construção. Servem aos testes
 * (oráculo de χ) e às instâncias de referência do DIMACS ({@link InstanciaReferencia}).
 */
public final class Construcoes {

    private Construcoes() {
    }

    /** n vértices e nenhuma aresta: χ = 1 (ou 0 se n = 0). */
    public static Grafo semArestas(int n) {
        return Grafo.construtor(n).construir();
    }

    /** Kn: χ = n. */
    public static Grafo completo(int n) {
        Grafo.Construtor c = Grafo.construtor(n);
        for (int u = 0; u < n; u++) {
            for (int v = u + 1; v < n; v++) {
                c.aresta(u, v);
            }
        }
        return c.construir();
    }

    /** Pn com n vértices: χ = 2 para n &gt;= 2. */
    public static Grafo caminho(int n) {
        Grafo.Construtor c = Grafo.construtor(n);
        for (int v = 0; v + 1 < n; v++) {
            c.aresta(v, v + 1);
        }
        return c.construir();
    }

    /** Cn, n &gt;= 3: χ = 2 se n é par, 3 se n é ímpar. */
    public static Grafo ciclo(int n) {
        if (n < 3) {
            throw new IllegalArgumentException("ciclo precisa de pelo menos 3 vértices: " + n);
        }
        Grafo.Construtor c = Grafo.construtor(n);
        for (int v = 0; v < n; v++) {
            c.aresta(v, (v + 1) % n);
        }
        return c.construir();
    }

    /** K(a, b): χ = 2 se a, b &gt;= 1. */
    public static Grafo bipartidoCompleto(int a, int b) {
        Grafo.Construtor c = Grafo.construtor(a + b);
        for (int u = 0; u < a; u++) {
            for (int v = a; v < a + b; v++) {
                c.aresta(u, v);
            }
        }
        return c.construir();
    }

    /** Roda: um ciclo de n vértices mais um centro ligado a todos. χ = 3 se n é par, 4 se n é ímpar. */
    public static Grafo roda(int n) {
        Grafo.Construtor c = Grafo.construtor(n + 1);
        for (int v = 0; v < n; v++) {
            c.aresta(v, (v + 1) % n);
            c.aresta(v, n);
        }
        return c.construir();
    }

    /**
     * Mycielskiano de G (Mycielski, 1955): para G com vértices v0..v(n-1), acrescenta cópias
     * u0..u(n-1) (ui ligado aos vizinhos de vi) e um vértice w ligado a todos os ui.
     * O resultado tem 2n + 1 vértices, 3m + n arestas, χ uma unidade maior e continua sem
     * triângulos se G não tinha. Por isso a clique máxima continua 2 enquanto χ cresce.
     */
    public static Grafo mycielskiano(Grafo g) {
        int n = g.vertices();
        Grafo.Construtor c = Grafo.construtor(2 * n + 1);
        for (int[] aresta : g.listaDeArestas()) {
            int a = aresta[0];
            int b = aresta[1];
            c.aresta(a, b);
            c.aresta(n + a, b);
            c.aresta(a, n + b);
        }
        for (int i = 0; i < n; i++) {
            c.aresta(n + i, 2 * n);
        }
        return c.construir();
    }

    /**
     * Grafo myciel{@code k} do DIMACS: K2 com o Mycielskiano aplicado k - 1 vezes. myciel3 é o
     * grafo de Grötzsch. χ(myciel k) = k + 1 e a clique máxima é 2.
     */
    public static Grafo myciel(int k) {
        if (k < 2) {
            throw new IllegalArgumentException("myciel começa em k = 2: " + k);
        }
        Grafo g = completo(2);
        for (int i = 1; i < k; i++) {
            g = mycielskiano(g);
        }
        return g;
    }

    /**
     * Grafo das rainhas lado×lado (queen{@code lado}_{@code lado} do DIMACS): um vértice por casa
     * do tabuleiro e uma aresta entre casas na mesma linha, coluna ou diagonal, ou seja, casas
     * que duas rainhas não podem ocupar juntas. Casa (l, c) é o vértice l·lado + c.
     */
    public static Grafo rainhas(int lado) {
        Grafo.Construtor c = Grafo.construtor(lado * lado);
        for (int l1 = 0; l1 < lado; l1++) {
            for (int c1 = 0; c1 < lado; c1++) {
                for (int l2 = 0; l2 < lado; l2++) {
                    for (int c2 = 0; c2 < lado; c2++) {
                        boolean mesmaCasa = l1 == l2 && c1 == c2;
                        boolean ataca = l1 == l2 || c1 == c2 || Math.abs(l1 - l2) == Math.abs(c1 - c2);
                        if (!mesmaCasa && ataca) {
                            c.aresta(l1 * lado + c1, l2 * lado + c2);
                        }
                    }
                }
            }
        }
        return c.construir();
    }
}
