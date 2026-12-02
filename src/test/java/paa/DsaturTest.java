package paa;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DsaturTest {

    @Test
    void sempreProduzColoracaoPropriaEmGrafosAleatorios() {
        for (int n : new int[] {1, 2, 5, 20, 100}) {
            for (double p : new double[] {0.1, 0.5, 0.9}) {
                for (int i = 0; i < 5; i++) {
                    Grafo g = Gerador.aleatorio(n, p, Gerador.semente(n, p, i));
                    Coloracao c = Dsatur.colorir(g);
                    assertTrue(Verificador.ehColoracaoPropria(g, c), "n=" + n + " p=" + p + " i=" + i);
                }
            }
        }
    }

    /** Toda coloração gulosa usa no máximo Δ + 1 cores; e nunca menos que χ. */
    @Test
    void ficaEntreANumeroCromaticoEGrauMaximoMaisUm() {
        for (int i = 0; i < 200; i++) {
            Grafo g = Gerador.aleatorio(7, 0.5, i);
            int cores = Dsatur.colorir(g).numeroDeCores();
            assertTrue(cores <= g.grauMaximo() + 1);
            assertTrue(cores >= ForcaBruta.numeroCromatico(g));
        }
    }

    /** Brélaz (1979) mostra que a DSATUR é exata em grafos bipartidos. */
    @Test
    void ehExataEmBipartidos() {
        for (int i = 0; i < 50; i++) {
            assertEquals(2, Dsatur.colorir(GrafosDeTeste.arvoreAleatoria(60, i)).numeroDeCores());
            assertEquals(2, Dsatur.colorir(GrafosDeTeste.bipartidoAleatorio(20, 30, 0.2, i)).numeroDeCores());
        }
        assertEquals(2, Dsatur.colorir(Construcoes.ciclo(100)).numeroDeCores());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("paa.GrafosDeTeste#comNumeroCromaticoConhecido")
    void colorePropriamenteFamiliasConhecidas(String nome, Grafo g, int chi) {
        Coloracao c = Dsatur.colorir(g);
        assertTrue(Verificador.ehColoracaoPropria(g, c));
        assertTrue(c.numeroDeCores() >= chi);
    }

    @Test
    void completoUsaNCores() {
        assertEquals(12, Dsatur.colorir(Construcoes.completo(12)).numeroDeCores());
    }

    @Test
    void ehDeterministica() {
        Grafo g = Gerador.aleatorio(80, 0.5, 1);
        assertArrayEquals(Dsatur.colorir(g).cores(), Dsatur.colorir(g).cores());
    }

    /** Coroa (K(n,n) sem emparelhamento perfeito): a ordem natural gulosa usa n cores, a DSATUR usa 2. */
    @Test
    void coroaQueEnganaOGulosoNaOrdemNatural() {
        int n = 6;
        Grafo.Construtor c = Grafo.construtor(2 * n);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    c.aresta(2 * i, 2 * j + 1);
                }
            }
        }
        assertEquals(2, Dsatur.colorir(c.construir()).numeroDeCores());
    }
}
