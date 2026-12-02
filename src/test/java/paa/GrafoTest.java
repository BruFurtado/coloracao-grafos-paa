package paa;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GrafoTest {

    @Test
    void arestaEhSimetricaEContadaUmaVez() {
        Grafo g = Grafo.construtor(3).aresta(0, 1).aresta(1, 0).aresta(1, 2).construir();
        assertEquals(2, g.arestas());
        assertTrue(g.adjacentes(0, 1));
        assertTrue(g.adjacentes(1, 0));
        assertFalse(g.adjacentes(0, 2));
        assertArrayEquals(new int[] {0, 2}, g.vizinhos(1));
        assertEquals(2, g.grau(1));
        assertEquals(2, g.grauMaximo());
    }

    @Test
    void lacoEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> Grafo.construtor(2).aresta(1, 1));
    }

    @Test
    void verticeForaDoIntervaloEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> Grafo.construtor(2).aresta(0, 2));
        assertThrows(IllegalArgumentException.class, () -> Grafo.construtor(2).aresta(-1, 0));
    }

    @Test
    void densidade() {
        assertEquals(1.0, Construcoes.completo(5).densidade(), 1e-12);
        assertEquals(0.0, Construcoes.semArestas(5).densidade(), 1e-12);
        assertEquals(0.0, Construcoes.semArestas(1).densidade(), 1e-12);
    }

    @Test
    void grafoVazio() {
        Grafo g = Grafo.construtor(0).construir();
        assertEquals(0, g.vertices());
        assertEquals(0, g.arestas());
        assertEquals(0, g.grauMaximo());
    }

    @Test
    void construtorContinuaUtilizavelSemAlterarGrafoJaConstruido() {
        Grafo.Construtor c = Grafo.construtor(3).aresta(0, 1);
        Grafo primeiro = c.construir();
        c.aresta(1, 2);
        assertEquals(1, primeiro.arestas());
        assertFalse(primeiro.adjacentes(1, 2));
    }
}
