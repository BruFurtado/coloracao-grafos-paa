package paa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class LeitorDimacsTest {

    @Test
    void leComentariosCabecalhoEArestas() throws IOException {
        String texto = "c triângulo com um vértice isolado\n"
                + "p edge 4 3\n"
                + "e 1 2\n"
                + "e 2 3\n"
                + "\n"
                + "e 1 3\n";
        Grafo g = LeitorDimacs.ler(new StringReader(texto));
        assertEquals(4, g.vertices());
        assertEquals(3, g.arestas());
        assertTrue(g.adjacentes(0, 2));
        assertEquals(0, g.grau(3));
    }

    @Test
    void arestaNosDoisSentidosContaUmaVez() throws IOException {
        Grafo g = LeitorDimacs.ler(new StringReader("p edge 2 2\ne 1 2\ne 2 1\n"));
        assertEquals(1, g.arestas());
    }

    @Test
    void lerORegistroDeUmaConstrucaoReproduzOGrafo() throws IOException {
        Grafo original = Construcoes.myciel(3);
        StringBuilder texto = new StringBuilder("p edge " + original.vertices() + " " + original.arestas() + "\n");
        for (int[] a : original.listaDeArestas()) {
            texto.append("e ").append(a[0] + 1).append(' ').append(a[1] + 1).append('\n');
        }
        Grafo lido = LeitorDimacs.ler(new StringReader(texto.toString()));
        assertEquals(original.arestas(), lido.arestas());
        for (int[] a : original.listaDeArestas()) {
            assertTrue(lido.adjacentes(a[0], a[1]));
        }
    }

    @Test
    void errosDeFormato() {
        assertThrows(IOException.class, () -> LeitorDimacs.ler(new StringReader("e 1 2\n")));
        assertThrows(IOException.class, () -> LeitorDimacs.ler(new StringReader("c só comentário\n")));
        assertThrows(IOException.class, () -> LeitorDimacs.ler(new StringReader("p edge 2 1\ne 1 3\n")));
        assertThrows(IOException.class, () -> LeitorDimacs.ler(new StringReader("p edge 2 1\ne 1 x\n")));
        assertThrows(IOException.class, () -> LeitorDimacs.ler(new StringReader("p edge 2 1\nx 1 2\n")));
    }
}
