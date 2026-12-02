package paa;

import java.util.Optional;

/**
 * Algoritmo exato para a versão de decisão: "G é k-colorível?".
 *
 * <p>É a versão que pertence a NP e é NP-Completa para k &gt;= 3. A resposta "sim" vem
 * acompanhada de um certificado (uma k-coloração), que o {@link Verificador} confere em
 * O(n + m). A resposta "não" não tem certificado curto conhecido: só a busca exaustiva a garante.
 *
 * <p>{@link #numeroCromatico} mostra a redução da versão de otimização à de decisão: perguntar
 * k = 1, 2, 3, ... até o primeiro "sim" dá χ(G) com no máximo n chamadas ao decisor. Ela não é
 * usada nos experimentos, que medem o {@link BranchAndBound}; serve de referência independente
 * nos testes.
 */
public final class DecisaoExata {

    private DecisaoExata() {
    }

    /** @return uma k-coloração de G, se existir; vazio caso contrário */
    public static Optional<Coloracao> kColoracao(Grafo g, int k) {
        if (k < 0) {
            throw new IllegalArgumentException("k negativo: " + k);
        }
        BuscaColoracao busca = new BuscaColoracao(g, k, 0, true, Long.MAX_VALUE);
        busca.executar();
        return Optional.ofNullable(busca.melhor()).map(Coloracao::new);
    }

    public static boolean ehKColorivel(Grafo g, int k) {
        return kColoracao(g, k).isPresent();
    }

    /** χ(G) por chamadas sucessivas à versão de decisão. */
    public static int numeroCromatico(Grafo g) {
        int k = 0;
        while (!ehKColorivel(g, k)) {
            k++;
        }
        return k;
    }
}
