package paa;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Os três experimentos do trabalho, cada um gravando um CSV em resultados/:
 * <ul>
 *   <li><b>comparacao</b>: branch-and-bound e DSATUR nos mesmos grafos G(n, p);</li>
 *   <li><b>crescimento</b>: só a DSATUR, com n dobrando, para ver o crescimento quadrático;</li>
 *   <li><b>referencia</b>: os dois algoritmos nas instâncias DIMACS de χ conhecido.</li>
 * </ul>
 */
public final class Experimentos {

    /**
     * Prazo de cada execução do branch-and-bound. O tempo do exato varia de microssegundos a horas
     * entre grafos do mesmo tamanho; o prazo mantém a duração do experimento previsível.
     */
    static final long PRAZO_NANOS = 10_000_000_000L;
    static final int REPETICOES = 5;
    static final int REPETICOES_CRESCIMENTO = 5;
    static final int INSTANCIAS_POR_PAR = 5;
    static final int RODADAS_AQUECIMENTO_JVM = 2000;

    static final int[] TAMANHOS = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
    static final double[] DENSIDADES = {0.1, 0.5, 0.9};
    static final int[] TAMANHOS_CRESCIMENTO = {250, 500, 1000, 2000, 4000, 8000};
    static final double DENSIDADE_CRESCIMENTO = 0.5;

    private static final Path PASTA = Path.of("resultados");
    private static final String COLUNAS_RESULTADO = "repeticao,tempo_ms,cores,limitante_inferior,nos,otimo";

    enum Algoritmo {
        DSATUR("dsatur"),
        BRANCH_AND_BOUND("branch_and_bound");

        final String nome;

        Algoritmo(String nome) {
            this.nome = nome;
        }
    }

    /**
     * Uma execução medida. Na DSATUR não há busca: nós = 0, limitante inferior vazio e
     * otimo = false, porque a heurística nunca prova que a sua coloração é ótima.
     */
    private static final class Medicao {
        final double tempoMs;
        final int cores;
        final Integer limitanteInferior;
        final long nos;
        final boolean otimo;

        Medicao(double tempoMs, int cores, Integer limitanteInferior, long nos, boolean otimo) {
            this.tempoMs = tempoMs;
            this.cores = cores;
            this.limitanteInferior = limitanteInferior;
            this.nos = nos;
            this.otimo = otimo;
        }

        String csv(int repeticao) {
            return String.format(Locale.ROOT, "%d,%.6f,%d,%s,%d,%b", repeticao, tempoMs, cores,
                    limitanteInferior == null ? "" : limitanteInferior.toString(), nos, otimo);
        }
    }

    private Experimentos() {
    }

    static void comparacao() {
        aquecerJvm();
        try (PrintWriter csv = abrir("comparacao.csv")) {
            csv.println("algoritmo,n,p,instancia,semente,arestas," + COLUNAS_RESULTADO);
            for (double p : DENSIDADES) {
                for (int n : TAMANHOS) {
                    for (int i = 0; i < INSTANCIAS_POR_PAR; i++) {
                        long semente = Gerador.semente(n, p, i);
                        Grafo g = Gerador.aleatorio(n, p, semente);
                        String prefixo = String.format(Locale.ROOT, "%.1f,%d,%d,%d,", p, i, semente, g.arestas());
                        for (Algoritmo algoritmo : Algoritmo.values()) {
                            String linha = algoritmo.nome + "," + n + "," + prefixo;
                            Medicao ultima = bloco(algoritmo, g, REPETICOES, (rep, m) -> csv.println(linha + m.csv(rep)));
                            System.out.printf(Locale.ROOT, "comparacao %-16s n=%-3d p=%.1f i=%d  %10.3f ms  %2d cores%s%n",
                                    algoritmo.nome, n, p, i, ultima.tempoMs, ultima.cores,
                                    estourou(algoritmo, ultima));
                        }
                        csv.flush();
                    }
                }
            }
        }
    }

    static void crescimento() {
        aquecerJvm();
        try (PrintWriter csv = abrir("crescimento.csv")) {
            csv.println("algoritmo,n,p,semente,arestas," + COLUNAS_RESULTADO);
            for (int n : TAMANHOS_CRESCIMENTO) {
                long semente = Gerador.semente(n, DENSIDADE_CRESCIMENTO, 0);
                Grafo g = Gerador.aleatorio(n, DENSIDADE_CRESCIMENTO, semente);
                String linha = String.format(Locale.ROOT, "%s,%d,%.1f,%d,%d,", Algoritmo.DSATUR.nome, n,
                        DENSIDADE_CRESCIMENTO, semente, g.arestas());
                Medicao ultima = bloco(Algoritmo.DSATUR, g, REPETICOES_CRESCIMENTO, (rep, m) -> csv.println(linha + m.csv(rep)));
                System.out.printf(Locale.ROOT, "crescimento dsatur n=%-5d %10.3f ms  %3d cores%n", n, ultima.tempoMs,
                        ultima.cores);
                csv.flush();
            }
        }
    }

    static void referencia() {
        aquecerJvm();
        try (PrintWriter csv = abrir("referencia.csv")) {
            csv.println("algoritmo,instancia,vertices,arestas,chi_conhecido," + COLUNAS_RESULTADO);
            for (InstanciaReferencia instancia : InstanciaReferencia.values()) {
                Grafo g = instancia.grafo();
                for (Algoritmo algoritmo : Algoritmo.values()) {
                    String linha = String.format(Locale.ROOT, "%s,%s,%d,%d,%d,", algoritmo.nome, instancia.nome,
                            g.vertices(), g.arestas(), instancia.numeroCromatico);
                    Medicao ultima = bloco(algoritmo, g, REPETICOES, (rep, m) -> csv.println(linha + m.csv(rep)));
                    System.out.printf(Locale.ROOT, "referencia %-16s %-9s %10.3f ms  %2d cores (χ=%d)%s%n",
                            algoritmo.nome, instancia.nome, ultima.tempoMs, ultima.cores, instancia.numeroCromatico,
                            estourou(algoritmo, ultima));
                    csv.flush();
                }
            }
        }
    }

    private static String estourou(Algoritmo algoritmo, Medicao m) {
        return algoritmo == Algoritmo.BRANCH_AND_BOUND && !m.otimo ? "  (prazo estourou)" : "";
    }

    private interface Registro {
        void execucao(int repeticao, Medicao medicao);
    }

    /**
     * Mede {@code repeticoes} execuções de um algoritmo no mesmo grafo. Se o branch-and-bound
     * estourar o prazo, as repetições seguintes são puladas: elas levariam o mesmo prazo e não
     * acrescentariam informação, só tempo de experimento.
     */
    private static Medicao bloco(Algoritmo algoritmo, Grafo g, int repeticoes, Registro registro) {
        Medicao ultima = null;
        for (int rep = 1; rep <= repeticoes; rep++) {
            ultima = medir(algoritmo, g);
            conferirLimitantes(algoritmo, ultima);
            registro.execucao(rep, ultima);
            if (!ultima.otimo && algoritmo == Algoritmo.BRANCH_AND_BOUND) {
                break;
            }
        }
        return ultima;
    }

    /** Cronometra só o algoritmo, com {@link System#nanoTime()}. A geração do grafo fica fora. */
    private static Medicao medir(Algoritmo algoritmo, Grafo g) {
        if (algoritmo == Algoritmo.DSATUR) {
            long inicio = System.nanoTime();
            Coloracao c = Dsatur.colorir(g);
            long fim = System.nanoTime();
            conferirColoracao(g, c);
            return new Medicao((fim - inicio) / 1e6, c.numeroDeCores(), null, 0, false);
        }
        long inicio = System.nanoTime();
        ResultadoExato r = BranchAndBound.resolver(g, PRAZO_NANOS);
        long fim = System.nanoTime();
        conferirColoracao(g, r.melhor());
        return new Medicao((fim - inicio) / 1e6, r.numeroDeCores(), r.limitanteInferior(), r.nos(), r.otimo());
    }

    /** Toda coloração medida passa pelo verificador, fora do cronômetro: um resultado errado aborta o experimento. */
    private static void conferirColoracao(Grafo g, Coloracao c) {
        if (!Verificador.ehColoracaoPropria(g, c)) {
            throw new IllegalStateException("coloração imprópria produzida: " + c);
        }
    }

    private static void conferirLimitantes(Algoritmo algoritmo, Medicao m) {
        if (m.limitanteInferior != null && m.limitanteInferior > m.cores) {
            throw new IllegalStateException(algoritmo.nome + ": limitante inferior acima da solução");
        }
    }

    /**
     * Roda os dois algoritmos milhares de vezes em grafos pequenos, descartando o resultado,
     * para que o compilador JIT já tenha otimizado o código quando a medição começar.
     */
    private static void aquecerJvm() {
        long soma = 0;
        for (int i = 0; i < RODADAS_AQUECIMENTO_JVM; i++) {
            Grafo g = Gerador.aleatorio(30, 0.5, i);
            soma += Dsatur.colorir(g).numeroDeCores();
            soma += BranchAndBound.resolver(g, PRAZO_NANOS).numeroDeCores();
        }
        if (soma == 42) {
            System.out.println(); // impede que o JIT descarte o laço como código morto
        }
    }

    private static PrintWriter abrir(String arquivo) {
        try {
            Files.createDirectories(PASTA);
            PrintWriter csv = new PrintWriter(Files.newBufferedWriter(PASTA.resolve(arquivo)));
            for (String linha : Ambiente.descrever()) {
                csv.println("# " + linha);
            }
            csv.println(String.format(Locale.ROOT, "# prazo do branch-and-bound: %d s; semente = 1000000*n + 1000*round(100*p) + instancia",
                    PRAZO_NANOS / 1_000_000_000L));
            return csv;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
