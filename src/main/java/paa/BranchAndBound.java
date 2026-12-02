package paa;

/**
 * Algoritmo exato para a versão de otimização: calcula χ(G) e uma coloração com χ(G) cores.
 *
 * <p>Segue o esquema de Brélaz (1979), aperfeiçoado por Sewell (1996) e San Segundo (2012):
 * <ol>
 *   <li><b>Limitante superior inicial:</b> a coloração do {@link Dsatur}. Só interessam
 *       colorações com menos cores do que ela.</li>
 *   <li><b>Limitante inferior:</b> o tamanho de uma {@link Clique#gulosa clique gulosa}. Se a
 *       DSATUR já usa esse número de cores, ela é ótima e a busca nem começa.</li>
 *   <li><b>Busca:</b> os vértices da clique recebem as cores 1..q, e o restante é colorido por
 *       backtracking em ordem DSATUR ({@link BuscaColoracao}). Cada coloração completa encontrada
 *       baixa o limite superior; a busca para quando ele encontra o limitante inferior ou quando
 *       a árvore inteira foi percorrida.</li>
 * </ol>
 *
 * <p>No pior caso a árvore tem O(k^n) nós, e o problema é NP-Difícil: não se conhece algoritmo
 * polinomial. Por isso a busca aceita um prazo; se ele estourar, o resultado traz a melhor
 * coloração encontrada e o limitante inferior, sem garantia de otimalidade.
 */
public final class BranchAndBound {

    private BranchAndBound() {
    }

    /** Executa sem prazo. Use só em grafos pequenos. */
    public static ResultadoExato resolver(Grafo g) {
        return resolverComPrazo(g, Long.MAX_VALUE);
    }

    /** @param limiteNanos tempo máximo de busca, em nanossegundos */
    public static ResultadoExato resolver(Grafo g, long limiteNanos) {
        long inicio = System.nanoTime();
        long prazo = limiteNanos >= Long.MAX_VALUE - inicio ? Long.MAX_VALUE : inicio + limiteNanos;
        return resolverComPrazo(g, prazo);
    }

    private static ResultadoExato resolverComPrazo(Grafo g, long prazoNanos) {
        if (g.vertices() == 0) {
            return new ResultadoExato(new Coloracao(new int[0]), 0, 0, true);
        }
        Coloracao heuristica = Dsatur.colorir(g);
        int[] clique = Clique.gulosa(g);
        int inferior = clique.length;
        if (heuristica.numeroDeCores() == inferior) {
            return new ResultadoExato(heuristica, inferior, 0, true);
        }

        BuscaColoracao busca = new BuscaColoracao(g, heuristica.numeroDeCores() - 1, inferior, false, prazoNanos);
        busca.fixarClique(clique);
        busca.executar();

        Coloracao melhor = busca.melhor() != null ? new Coloracao(busca.melhor()) : heuristica;
        boolean otimo = !busca.estourouPrazo();
        return new ResultadoExato(melhor, otimo ? melhor.numeroDeCores() : inferior, busca.nos(), otimo);
    }
}
