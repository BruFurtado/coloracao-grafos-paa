package paa;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GeradorTest {

    @Test
    void mesmaSementeGeraOMesmoGrafo() {
        Grafo a = Gerador.aleatorio(50, 0.3, 7);
        Grafo b = Gerador.aleatorio(50, 0.3, 7);
        assertEquals(a.arestas(), b.arestas());
        for (int v = 0; v < 50; v++) {
            assertArrayEquals(a.vizinhos(v), b.vizinhos(v));
        }
    }

    @Test
    void sementesDiferentesGeramGrafosDiferentes() {
        Grafo a = Gerador.aleatorio(50, 0.5, 1);
        Grafo b = Gerador.aleatorio(50, 0.5, 2);
        boolean diferentes = false;
        for (int v = 0; v < 50 && !diferentes; v++) {
            diferentes = !java.util.Arrays.equals(a.vizinhos(v), b.vizinhos(v));
        }
        assertTrue(diferentes);
    }

    @Test
    void extremosDeP() {
        assertEquals(0, Gerador.aleatorio(30, 0.0, 1).arestas());
        assertEquals(30 * 29 / 2, Gerador.aleatorio(30, 1.0, 1).arestas());
    }

    /** Com n = 400 há 79.800 pares; o desvio padrão da densidade é ~0,002, então 0,02 é folga de sobra. */
    @Test
    void densidadeProximaDeP() {
        for (double p : new double[] {0.1, 0.5, 0.9}) {
            assertEquals(p, Gerador.aleatorio(400, p, 3).densidade(), 0.02);
        }
    }

    @Test
    void pForaDoIntervaloEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> Gerador.aleatorio(5, 1.5, 1));
        assertThrows(IllegalArgumentException.class, () -> Gerador.aleatorio(5, -0.1, 1));
    }

    @Test
    void sementesDosExperimentosNaoColidem() {
        assertNotEquals(Gerador.semente(10, 0.1, 0), Gerador.semente(10, 0.1, 1));
        assertNotEquals(Gerador.semente(10, 0.1, 0), Gerador.semente(10, 0.5, 0));
        assertNotEquals(Gerador.semente(10, 0.1, 0), Gerador.semente(20, 0.1, 0));
    }
}
