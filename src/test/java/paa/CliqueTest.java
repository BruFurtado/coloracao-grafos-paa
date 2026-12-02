package paa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CliqueTest {

    @Test
    void devolveUmaCliqueDeVerdade() {
        for (int i = 0; i < 30; i++) {
            Grafo g = Gerador.aleatorio(40, 0.5, i);
            int[] clique = Clique.gulosa(g);
            for (int a = 0; a < clique.length; a++) {
                for (int b = a + 1; b < clique.length; b++) {
                    assertTrue(g.adjacentes(clique[a], clique[b]));
                }
            }
        }
    }

    @Test
    void tamanhosConhecidos() {
        assertEquals(6, Clique.gulosa(Construcoes.completo(6)).length);
        assertEquals(2, Clique.gulosa(Construcoes.bipartidoCompleto(4, 4)).length);
        assertEquals(1, Clique.gulosa(Construcoes.semArestas(3)).length);
        assertEquals(0, Clique.gulosa(Grafo.construtor(0).construir()).length);
        assertEquals(5, Clique.gulosa(Construcoes.rainhas(5)).length);
    }
}
