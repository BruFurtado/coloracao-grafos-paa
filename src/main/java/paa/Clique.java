package paa;

import java.util.Arrays;

/**
 * Clique gulosa, usada como limitante inferior do número cromático: os vértices de uma
 * clique de tamanho q precisam de q cores distintas, então χ(G) &gt;= q.
 *
 * <p>Para cada vértice inicial, cresce uma clique acrescentando repetidamente o candidato
 * (adjacente a todos da clique) de maior grau; fica com a maior clique obtida. Custa O(n³)
 * no pior caso, desprezível diante da busca exponencial que ela ajuda a podar.
 */
public final class Clique {

    private Clique() {
    }

    public static int[] gulosa(Grafo g) {
        int n = g.vertices();
        int[] maior = new int[0];
        for (int inicio = 0; inicio < n; inicio++) {
            int[] clique = crescer(g, inicio);
            if (clique.length > maior.length) {
                maior = clique;
            }
        }
        return maior;
    }

    private static int[] crescer(Grafo g, int inicio) {
        int n = g.vertices();
        int[] clique = new int[n];
        int tamanho = 0;
        clique[tamanho++] = inicio;
        boolean[] candidato = new boolean[n];
        for (int v : g.vizinhos(inicio)) {
            candidato[v] = true;
        }
        while (true) {
            int escolhido = -1;
            for (int v = 0; v < n; v++) {
                if (candidato[v] && (escolhido < 0 || g.grau(v) > g.grau(escolhido))) {
                    escolhido = v;
                }
            }
            if (escolhido < 0) {
                return Arrays.copyOf(clique, tamanho);
            }
            clique[tamanho++] = escolhido;
            for (int v = 0; v < n; v++) {
                candidato[v] = candidato[v] && g.adjacentes(escolhido, v);
            }
        }
    }
}
