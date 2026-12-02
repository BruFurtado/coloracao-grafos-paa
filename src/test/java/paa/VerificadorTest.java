package paa;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VerificadorTest {

    private final Grafo triangulo = Construcoes.completo(3);

    @Test
    void aceitaColoracaoPropriaDentroDeK() {
        assertTrue(Verificador.ehKColoracao(triangulo, new int[] {1, 2, 3}, 3));
        assertTrue(Verificador.ehKColoracao(triangulo, new int[] {3, 1, 2}, 4));
    }

    @Test
    void rejeitaVizinhosComMesmaCor() {
        assertFalse(Verificador.ehKColoracao(triangulo, new int[] {1, 2, 1}, 3));
        assertFalse(Verificador.ehColoracaoPropria(triangulo, new int[] {1, 2, 1}));
    }

    @Test
    void rejeitaCorForaDe1aK() {
        assertFalse(Verificador.ehKColoracao(triangulo, new int[] {1, 2, 3}, 2));
        assertFalse(Verificador.ehKColoracao(triangulo, new int[] {0, 1, 2}, 3));
    }

    @Test
    void rejeitaCertificadoDeTamanhoErrado() {
        assertFalse(Verificador.ehKColoracao(triangulo, new int[] {1, 2}, 3));
        assertFalse(Verificador.ehColoracaoPropria(triangulo, new int[] {1, 2, 3, 4}));
    }

    @Test
    void verticesNaoAdjacentesPodemRepetirCor() {
        assertTrue(Verificador.ehKColoracao(Construcoes.caminho(3), new int[] {1, 2, 1}, 2));
    }
}
