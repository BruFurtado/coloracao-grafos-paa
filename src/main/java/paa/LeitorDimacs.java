package paa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lê grafos no formato .col do DIMACS: linhas "c" são comentários, "p edge n m" declara o
 * número de vértices, e cada "e u v" é uma aresta com vértices numerados a partir de 1.
 * Arestas repetidas (o mesmo par nos dois sentidos, comum na coleção) são contadas uma vez.
 */
public final class LeitorDimacs {

    private LeitorDimacs() {
    }

    public static Grafo ler(Path arquivo) throws IOException {
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.US_ASCII)) {
            return ler(leitor);
        }
    }

    public static Grafo ler(Reader fonte) throws IOException {
        BufferedReader leitor = fonte instanceof BufferedReader ? (BufferedReader) fonte : new BufferedReader(fonte);
        Grafo.Construtor construtor = null;
        String linha;
        int numeroLinha = 0;
        while ((linha = leitor.readLine()) != null) {
            numeroLinha++;
            String[] partes = linha.trim().split("\\s+");
            switch (partes[0]) {
                case "":
                case "c":
                    break;
                case "p":
                    if (construtor != null) {
                        throw new IOException("linha " + numeroLinha + ": segunda linha 'p'");
                    }
                    if (partes.length < 3) {
                        throw new IOException("linha " + numeroLinha + ": esperado 'p edge <n> <m>'");
                    }
                    construtor = Grafo.construtor(inteiro(partes[2], numeroLinha));
                    break;
                case "e":
                    if (construtor == null) {
                        throw new IOException("linha " + numeroLinha + ": aresta antes da linha 'p'");
                    }
                    if (partes.length < 3) {
                        throw new IOException("linha " + numeroLinha + ": esperado 'e <u> <v>'");
                    }
                    try {
                        construtor.aresta(inteiro(partes[1], numeroLinha) - 1, inteiro(partes[2], numeroLinha) - 1);
                    } catch (IllegalArgumentException e) {
                        throw new IOException("linha " + numeroLinha + ": " + e.getMessage(), e);
                    }
                    break;
                default:
                    throw new IOException("linha " + numeroLinha + ": tipo de linha desconhecido '" + partes[0] + "'");
            }
        }
        if (construtor == null) {
            throw new IOException("arquivo sem linha 'p'");
        }
        return construtor.construir();
    }

    private static int inteiro(String texto, int numeroLinha) throws IOException {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IOException("linha " + numeroLinha + ": número inválido '" + texto + "'", e);
        }
    }
}
