package paa;

import java.util.function.Supplier;

/**
 * Instâncias de referência da coleção de coloração do DIMACS (Johnson e Trick, 1996), geradas
 * por construção em vez de lidas de arquivo, para que o projeto rode sem baixar nada e cada grafo
 * possa ser conferido por teste. Os números de vértices e arestas e o χ são os publicados na
 * coleção; os testes conferem que a construção os reproduz.
 * O arquivo .col do DIMACS lista cada aresta nos dois sentidos nas rainhas, então lá aparece o
 * dobro das arestas daqui.
 */
public enum InstanciaReferencia {
    MYCIEL3("myciel3", 11, 20, 4, () -> Construcoes.myciel(3)),
    MYCIEL4("myciel4", 23, 71, 5, () -> Construcoes.myciel(4)),
    MYCIEL5("myciel5", 47, 236, 6, () -> Construcoes.myciel(5)),
    MYCIEL6("myciel6", 95, 755, 7, () -> Construcoes.myciel(6)),
    QUEEN5_5("queen5_5", 25, 160, 5, () -> Construcoes.rainhas(5)),
    QUEEN6_6("queen6_6", 36, 290, 7, () -> Construcoes.rainhas(6)),
    QUEEN7_7("queen7_7", 49, 476, 7, () -> Construcoes.rainhas(7)),
    QUEEN8_8("queen8_8", 64, 728, 9, () -> Construcoes.rainhas(8));

    public final String nome;
    public final int vertices;
    public final int arestas;
    public final int numeroCromatico;
    private final Supplier<Grafo> construcao;

    InstanciaReferencia(String nome, int vertices, int arestas, int numeroCromatico, Supplier<Grafo> construcao) {
        this.nome = nome;
        this.vertices = vertices;
        this.arestas = arestas;
        this.numeroCromatico = numeroCromatico;
        this.construcao = construcao;
    }

    public Grafo grafo() {
        return construcao.get();
    }
}
