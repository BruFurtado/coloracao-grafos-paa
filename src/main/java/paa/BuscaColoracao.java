package paa;

/**
 * Motor de backtracking compartilhado pelo {@link BranchAndBound} e pela {@link DecisaoExata}.
 *
 * <p>Procura colorações próprias com no máximo {@code limiteDeCores} cores, colorindo um
 * vértice por vez na ordem DSATUR dinâmica: maior grau de saturação, desempate pelo maior
 * grau no subgrafo não colorido e, depois, pelo menor índice. Para cada vértice tenta as cores
 * 1..min(usadas + 1, limite) que nenhum vizinho usa. Abrir no máximo uma cor nova por nível
 * elimina as colorações que só diferem por uma permutação de cores, que são equivalentes.
 *
 * <p>Ao encontrar uma coloração completa, o motor a guarda e baixa o limite para uma cor a
 * menos (modo otimização) ou para a busca (modo decisão). Um nó é cada chamada recursiva,
 * isto é, cada coloração parcial visitada.
 */
final class BuscaColoracao {

    /** Quantos nós visitar entre duas consultas ao relógio, para que o relógio não pese no tempo medido. */
    private static final int NOS_ENTRE_CONSULTAS = 1 << 12;

    private final Grafo g;
    private final int n;
    private final boolean pararNaPrimeira;
    private final long prazoNanos;

    private final int[] cores;
    /** vizinhosComCor[v][c]: quantos vizinhos de v têm a cor c. */
    private final int[][] vizinhosComCor;
    private final int[] saturacao;
    private final int[] grauNaoColorido;
    private int coloridos;

    private int limiteDeCores;
    private int parada;
    private int[] melhor;
    private long nos;
    private boolean estourouPrazo;

    /**
     * @param limiteDeCores    só aceita colorações com no máximo este número de cores
     * @param parada           no modo otimização, para quando o limite cair abaixo deste valor
     *                         (o limitante inferior): nenhuma coloração melhor pode existir
     * @param pararNaPrimeira  modo decisão: para na primeira coloração encontrada
     * @param prazoNanos       instante de {@link System#nanoTime()} em que a busca desiste; {@link Long#MAX_VALUE} para nunca
     */
    BuscaColoracao(Grafo g, int limiteDeCores, int parada, boolean pararNaPrimeira, long prazoNanos) {
        this.g = g;
        this.n = g.vertices();
        this.limiteDeCores = limiteDeCores;
        this.parada = parada;
        this.pararNaPrimeira = pararNaPrimeira;
        this.prazoNanos = prazoNanos;
        this.cores = new int[n];
        this.vizinhosComCor = new int[n][Math.max(limiteDeCores, 0) + 2];
        this.saturacao = new int[n];
        this.grauNaoColorido = new int[n];
        for (int v = 0; v < n; v++) {
            grauNaoColorido[v] = g.grau(v);
        }
    }

    /**
     * Fixa as cores 1..|clique| nos vértices de uma clique antes da busca. Toda coloração
     * própria dá cores distintas aos vértices de uma clique, e renomear cores não muda a
     * coloração, então essa fixação não descarta nenhuma solução.
     *
     * @return false se a clique precisa de mais cores que o limite
     */
    boolean fixarClique(int[] clique) {
        if (clique.length > limiteDeCores) {
            return false;
        }
        for (int i = 0; i < clique.length; i++) {
            atribuir(clique[i], i + 1);
        }
        return true;
    }

    /** Executa a busca a partir das cores já fixadas. */
    void executar() {
        int usadas = 0;
        for (int v = 0; v < n; v++) {
            usadas = Math.max(usadas, cores[v]);
        }
        buscar(usadas);
    }

    private void buscar(int usadas) {
        nos++;
        if ((nos & (NOS_ENTRE_CONSULTAS - 1)) == 0 && System.nanoTime() - prazoNanos > 0) {
            estourouPrazo = true;
        }
        if (estourouPrazo) {
            return;
        }
        // Poda: a coloração parcial já usa mais cores que o limite atual, então nenhum completamento a melhora.
        if (usadas > limiteDeCores) {
            return;
        }
        if (coloridos == n) {
            melhor = cores.clone();
            limiteDeCores = usadas - 1;
            return;
        }

        int v = escolherVertice();
        int maiorCor = Math.min(usadas + 1, limiteDeCores);
        for (int cor = 1; cor <= maiorCor; cor++) {
            if (vizinhosComCor[v][cor] != 0) {
                continue;
            }
            atribuir(v, cor);
            buscar(Math.max(usadas, cor));
            desfazer(v, cor);
            if (terminou()) {
                return;
            }
            // Achar uma coloração baixa o limite: cores acima dele não valem mais a pena.
            maiorCor = Math.min(maiorCor, limiteDeCores);
        }
    }

    private boolean terminou() {
        return estourouPrazo || (melhor != null && (pararNaPrimeira || limiteDeCores < parada));
    }

    private int escolherVertice() {
        int escolhido = -1;
        for (int v = 0; v < n; v++) {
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

    private void atribuir(int v, int cor) {
        cores[v] = cor;
        coloridos++;
        for (int u : g.vizinhos(v)) {
            grauNaoColorido[u]--;
            if (vizinhosComCor[u][cor]++ == 0) {
                saturacao[u]++;
            }
        }
    }

    private void desfazer(int v, int cor) {
        cores[v] = 0;
        coloridos--;
        for (int u : g.vizinhos(v)) {
            grauNaoColorido[u]++;
            if (--vizinhosComCor[u][cor] == 0) {
                saturacao[u]--;
            }
        }
    }

    /** Melhor coloração encontrada, ou null se nenhuma coube no limite. */
    int[] melhor() {
        return melhor;
    }

    long nos() {
        return nos;
    }

    boolean estourouPrazo() {
        return estourouPrazo;
    }
}
