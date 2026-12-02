package paa;

import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

/** Grafos com χ conhecido e geradores auxiliares compartilhados pelos testes dos algoritmos. */
final class GrafosDeTeste {

    private GrafosDeTeste() {
    }

    /** (nome, grafo, χ) para famílias com número cromático conhecido por construção. */
    static Stream<Arguments> comNumeroCromaticoConhecido() {
        return Stream.of(
                Arguments.of("vazio", Grafo.construtor(0).construir(), 0),
                Arguments.of("1 vértice", Construcoes.semArestas(1), 1),
                Arguments.of("sem arestas", Construcoes.semArestas(6), 1),
                Arguments.of("K2", Construcoes.completo(2), 2),
                Arguments.of("K7", Construcoes.completo(7), 7),
                Arguments.of("caminho 10", Construcoes.caminho(10), 2),
                Arguments.of("ciclo par 8", Construcoes.ciclo(8), 2),
                Arguments.of("ciclo ímpar 9", Construcoes.ciclo(9), 3),
                Arguments.of("K(3,5)", Construcoes.bipartidoCompleto(3, 5), 2),
                Arguments.of("roda par 6", Construcoes.roda(6), 3),
                Arguments.of("roda ímpar 7", Construcoes.roda(7), 4),
                Arguments.of("árvore aleatória", arvoreAleatoria(40, 7), 2),
                Arguments.of("bipartido aleatório", bipartidoAleatorio(15, 15, 0.4, 3), 2),
                Arguments.of("myciel3 (Grötzsch)", Construcoes.myciel(3), 4),
                Arguments.of("myciel4", Construcoes.myciel(4), 5),
                Arguments.of("queen5_5", Construcoes.rainhas(5), 5),
                Arguments.of("queen6_6", Construcoes.rainhas(6), 7));
    }

    /** Árvore com n vértices: cada vértice v &gt; 0 se liga a um vértice anterior sorteado. */
    static Grafo arvoreAleatoria(int n, long semente) {
        Random r = new Random(semente);
        Grafo.Construtor c = Grafo.construtor(n);
        for (int v = 1; v < n; v++) {
            c.aresta(v, r.nextInt(v));
        }
        return c.construir();
    }

    /** Bipartido com lados a e b e pelo menos uma aresta; cada aresta entre lados com probabilidade p. */
    static Grafo bipartidoAleatorio(int a, int b, double p, long semente) {
        Random r = new Random(semente);
        Grafo.Construtor c = Grafo.construtor(a + b);
        c.aresta(0, a);
        for (int u = 0; u < a; u++) {
            for (int v = a; v < a + b; v++) {
                if (r.nextDouble() < p) {
                    c.aresta(u, v);
                }
            }
        }
        return c.construir();
    }
}
