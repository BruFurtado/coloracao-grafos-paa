package paa;

import java.util.BitSet;

/**
 * Heurística DSATUR (Brélaz, 1979).
 *
 * <p>A cada passo escolhe o vértice não colorido de maior grau de saturação (número de
 * cores distintas já usadas nos vizinhos). Em caso de empate, escolhe o de maior grau no
 * subgrafo dos vértices ainda não coloridos e, persistindo o empate, o de menor índice, para
 * que o resultado seja determinístico. O vértice escolhido recebe a menor cor que nenhum
 * vizinho usa, e a decisão nunca é desfeita.
 *
 * <p>Custo: a escolha do vértice varre os n vértices a cada um dos n passos, O(n²); a
 * atualização das saturações percorre cada aresta duas vezes ao todo, O(m). Total O(n² + m),
 * que é O(n²) porque m &lt; n².
 */
public final class Dsatur {

    private Dsatur() {
    }

    public static Coloracao colorir(Grafo g) {
        int n = g.vertices();
        int[] cores = new int[n];
        int[] saturacao = new int[n];
        int[] grauNaoColorido = new int[n];
        BitSet[] coresVizinhas = new BitSet[n];
        for (int v = 0; v < n; v++) {
            grauNaoColorido[v] = g.grau(v);
            coresVizinhas[v] = new BitSet();
        }

        for (int passo = 0; passo < n; passo++) {
            int v = escolherVertice(cores, saturacao, grauNaoColorido);
            int cor = coresVizinhas[v].nextClearBit(1);
            cores[v] = cor;
            for (int u : g.vizinhos(v)) {
                grauNaoColorido[u]--;
                if (cores[u] == 0 && !coresVizinhas[u].get(cor)) {
                    coresVizinhas[u].set(cor);
                    saturacao[u]++;
                }
            }
        }
        return new Coloracao(cores);
    }

    private static int escolherVertice(int[] cores, int[] saturacao, int[] grauNaoColorido) {
        int escolhido = -1;
        for (int v = 0; v < cores.length; v++) {
            if (cores[v] != 0) {
                continue;
            }
            if (escolhido < 0
                    || saturacao[v] > saturacao[escolhido]
                    || (saturacao[v] == saturacao[escolhido] && grauNaoColorido[v] > grauNaoColorido[escolhido])) {
                escolhido = v;
            }
        }
        return escolhido;
    }
}
