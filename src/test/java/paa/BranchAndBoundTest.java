package paa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class BranchAndBoundTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("paa.GrafosDeTeste#comNumeroCromaticoConhecido")
    void encontraONumeroCromaticoConhecido(String nome, Grafo g, int chi) {
        ResultadoExato r = BranchAndBound.resolver(g);
        assertTrue(r.otimo());
        assertEquals(chi, r.numeroDeCores());
        assertEquals(chi, r.limitanteInferior());
        assertTrue(Verificador.ehKColoracao(g, r.melhor().cores(), chi));
    }

    /** Oráculo independente: a definição de χ aplicada por força bruta. */
    @Test
    void concordaComForcaBrutaEmGrafosPequenos() {
        for (int n = 1; n <= 7; n++) {
            for (double p : new double[] {0.2, 0.5, 0.8}) {
                for (int i = 0; i < 15; i++) {
                    Grafo g = Gerador.aleatorio(n, p, Gerador.semente(n, p, i));
                    assertEquals(ForcaBruta.numeroCromatico(g), BranchAndBound.resolver(g).numeroDeCores(),
                            "n=" + n + " p=" + p + " i=" + i);
                }
            }
        }
    }

    /** A redução otimização → decisão (k crescente) e o branch-and-bound dão o mesmo χ. */
    @Test
    void concordaComAReducaoParaDecisao() {
        for (int n : new int[] {10, 15, 20}) {
            for (double p : new double[] {0.1, 0.5, 0.9}) {
                for (int i = 0; i < 5; i++) {
                    Grafo g = Gerador.aleatorio(n, p, Gerador.semente(n, p, i));
                    assertEquals(DecisaoExata.numeroCromatico(g), BranchAndBound.resolver(g).numeroDeCores(),
                            "n=" + n + " p=" + p + " i=" + i);
                }
            }
        }
    }

    @Test
    void ficaEntreCliqueEDsatur() {
        for (int i = 0; i < 20; i++) {
            Grafo g = Gerador.aleatorio(25, 0.5, i);
            ResultadoExato r = BranchAndBound.resolver(g);
            assertTrue(r.numeroDeCores() <= Dsatur.colorir(g).numeroDeCores());
            assertTrue(r.numeroDeCores() >= Clique.gulosa(g).length);
            assertTrue(Verificador.ehColoracaoPropria(g, r.melhor()));
        }
    }

    @Test
    void naoExploraNosQuandoDsaturJaAtingeAClique() {
        ResultadoExato r = BranchAndBound.resolver(Construcoes.completo(10));
        assertEquals(0, r.nos());
    }

    /** Com prazo curto num grafo difícil, devolve a melhor coloração e os limitantes, sem declarar ótimo. */
    @Test
    void respeitaOPrazoEDevolveLimitantes() {
        Grafo g = Construcoes.myciel(6);
        long inicio = System.nanoTime();
        ResultadoExato r = BranchAndBound.resolver(g, 50_000_000L);
        long decorridoMs = (System.nanoTime() - inicio) / 1_000_000;
        assertFalse(r.otimo());
        assertTrue(decorridoMs < 2_000, "demorou " + decorridoMs + " ms");
        assertEquals(2, r.limitanteInferior());
        assertTrue(r.numeroDeCores() >= 7);
        assertTrue(Verificador.ehColoracaoPropria(g, r.melhor()));
    }
}
