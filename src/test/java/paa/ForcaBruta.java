package paa;

/**
 * Oráculo dos testes: χ(G) pela definição, testando todas as k^n atribuições para
 * k = 1, 2, ... sem nenhuma poda nem heurística. Só para grafos de até ~7 vértices.
 * Por não compartilhar código com os algoritmos testados, um erro neles não se repete aqui.
 */
final class ForcaBruta {

    private ForcaBruta() {
    }

    static int numeroCromatico(Grafo g) {
        int n = g.vertices();
        if (n == 0) {
            return 0;
        }
        for (int k = 1; ; k++) {
            int[] cores = new int[n];
            java.util.Arrays.fill(cores, 1);
            do {
                if (Verificador.ehColoracaoPropria(g, cores)) {
                    return k;
                }
            } while (proxima(cores, k));
        }
    }

    /** Avança cores como um número na base k (dígitos 1..k); false quando dá a volta. */
    private static boolean proxima(int[] cores, int k) {
        for (int i = 0; i < cores.length; i++) {
            if (cores[i] < k) {
                cores[i]++;
                return true;
            }
            cores[i] = 1;
        }
        return false;
    }
}
