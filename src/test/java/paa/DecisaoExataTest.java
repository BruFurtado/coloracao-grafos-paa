package paa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DecisaoExataTest {

    /** Respostas "sim" para k = χ e "não" para k = χ - 1: é exatamente a definição de χ. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("paa.GrafosDeTeste#comNumeroCromaticoConhecido")
    void simEmChiENaoAbaixo(String nome, Grafo g, int chi) {
        Optional<Coloracao> certificado = DecisaoExata.kColoracao(g, chi);
        assertTrue(certificado.isPresent());
        assertTrue(Verificador.ehKColoracao(g, certificado.get().cores(), chi));
        if (chi > 0) {
            assertFalse(DecisaoExata.ehKColorivel(g, chi - 1));
        }
        assertEquals(chi, DecisaoExata.numeroCromatico(g));
    }

    @Test
    void monotonicaEmK() {
        Grafo g = Construcoes.ciclo(7);
        assertFalse(DecisaoExata.ehKColorivel(g, 2));
        for (int k = 3; k <= 8; k++) {
            assertTrue(DecisaoExata.ehKColorivel(g, k), "k=" + k);
        }
    }

    @Test
    void concordaComForcaBruta() {
        for (int i = 0; i < 60; i++) {
            Grafo g = Gerador.aleatorio(7, 0.5, 100 + i);
            int chi = ForcaBruta.numeroCromatico(g);
            assertTrue(DecisaoExata.ehKColorivel(g, chi));
            assertFalse(DecisaoExata.ehKColorivel(g, chi - 1));
        }
    }

    @Test
    void kNegativoEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> DecisaoExata.ehKColorivel(Construcoes.completo(2), -1));
    }
}
