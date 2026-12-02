package paa;

/**
 * Verificador da versão de decisão: dado G, k e um certificado (uma cor por vértice),
 * responde se o certificado é uma k-coloração de G.
 *
 * <p>Percorre cada vértice e cada aresta uma vez, então roda em O(n + m). É este
 * algoritmo polinomial que coloca a versão de decisão da Coloração de Grafos em NP.
 */
public final class Verificador {

    private Verificador() {
    }

    public static boolean ehKColoracao(Grafo g, int[] cores, int k) {
        if (cores.length != g.vertices()) {
            return false;
        }
        for (int cor : cores) {
            if (cor < 1 || cor > k) {
                return false;
            }
        }
        return ehColoracaoPropria(g, cores);
    }

    /** Nenhuma aresta liga dois vértices de mesma cor. Não confere o intervalo das cores. */
    public static boolean ehColoracaoPropria(Grafo g, int[] cores) {
        if (cores.length != g.vertices()) {
            return false;
        }
        for (int u = 0; u < g.vertices(); u++) {
            for (int v : g.vizinhos(u)) {
                if (cores[u] == cores[v]) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean ehColoracaoPropria(Grafo g, Coloracao c) {
        return ehColoracaoPropria(g, c.cores());
    }
}
