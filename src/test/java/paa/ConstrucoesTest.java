package paa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** As construções reproduzem os tamanhos esperados, inclusive os publicados pelo DIMACS. */
class ConstrucoesTest {

    @ParameterizedTest
    @EnumSource(InstanciaReferencia.class)
    void instanciaDeReferenciaTemOsTamanhosPublicados(InstanciaReferencia instancia) {
        Grafo g = instancia.grafo();
        assertEquals(instancia.vertices, g.vertices(), instancia.nome + ": vértices");
        assertEquals(instancia.arestas, g.arestas(), instancia.nome + ": arestas");
    }

    @Test
    void mycielskianoTriplicaArestasEMaisN() {
        Grafo c5 = Construcoes.ciclo(5);
        Grafo m = Construcoes.mycielskiano(c5);
        assertEquals(11, m.vertices());
        assertEquals(3 * 5 + 5, m.arestas());
    }

    @Test
    void mycielNaoTemTriangulo() {
        for (int k = 3; k <= 5; k++) {
            assertEquals(2, Clique.gulosa(Construcoes.myciel(k)).length, "myciel" + k);
            assertTrue(semTriangulo(Construcoes.myciel(k)), "myciel" + k);
        }
    }

    @Test
    void myciel2EhOCicloDe5() {
        Grafo g = Construcoes.myciel(2);
        assertEquals(5, g.vertices());
        assertEquals(5, g.arestas());
        for (int v = 0; v < 5; v++) {
            assertEquals(2, g.grau(v));
        }
    }

    @Test
    void rainhasLigaLinhaColunaEDiagonal() {
        Grafo g = Construcoes.rainhas(4);
        assertTrue(g.adjacentes(0, 3));   // mesma linha
        assertTrue(g.adjacentes(0, 12));  // mesma coluna
        assertTrue(g.adjacentes(0, 15));  // diagonal principal
        assertTrue(g.adjacentes(3, 12));  // diagonal secundária
        assertTrue(!g.adjacentes(0, 6));  // pulo de cavalo
    }

    @Test
    void tamanhosDasFamiliasSimples() {
        assertEquals(10, Construcoes.completo(5).arestas());
        assertEquals(4, Construcoes.caminho(5).arestas());
        assertEquals(6, Construcoes.ciclo(6).arestas());
        assertEquals(12, Construcoes.bipartidoCompleto(3, 4).arestas());
        assertEquals(10, Construcoes.roda(5).arestas());
        assertEquals(0, Construcoes.semArestas(5).arestas());
    }

    private static boolean semTriangulo(Grafo g) {
        for (int[] aresta : g.listaDeArestas()) {
            for (int w : g.vizinhos(aresta[0])) {
                if (g.adjacentes(aresta[1], w)) {
                    return false;
                }
            }
        }
        return true;
    }
}
