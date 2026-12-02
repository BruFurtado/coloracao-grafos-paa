# Coloração de Grafos: estudo de um problema NP-Completo

Trabalho prático de Projeto e Análise de Algoritmos (PUC Minas), de Bruna de Lima Furtado e Melissa Rebeca de Souza Araujo.

O trabalho estuda a Coloração de Grafos e compara experimentalmente dois algoritmos que calculam quantas cores são necessárias para colorir um grafo:

- **Branch-and-bound (exato):** encontra o número cromático χ(G), o menor número de cores possível, e prova que ele é ótimo. O tempo é exponencial no pior caso, por isso cada execução tem um prazo de 10 s.
- **DSATUR (heurística):** colore o grafo em O(n²), sem voltar atrás. É rápida, mas não garante usar o menor número de cores.

A NP-completude vale para a **versão de decisão** do problema ("G pode ser colorido com k cores?"). Por isso o projeto também implementa:

- **o decisor exato** (`DecisaoExata`), que responde essa pergunta;
- **o verificador** (`Verificador`), que confere em O(n + m) se uma coloração proposta é válida;
- **a redução da otimização para a decisão** (`DecisaoExata.numeroCromatico`), que acha χ(G) perguntando k = 1, 2, 3, … até a primeira resposta "sim".

A fundamentação teórica, a justificativa de cada escolha de projeto e a análise dos resultados estão no relatório entregue junto com este repositório.

## Requisitos

**Java 11 ou superior.** Não é preciso instalar o Maven: o `./mvnw` (ou `mvnw.cmd`, no Windows) baixa o Maven na primeira execução.

## Como usar

### 1. Rodar os testes

```bash
./mvnw test
```

São 101 testes. Eles comparam os algoritmos com resultados conhecidos por outros meios:

- **Força bruta:** em grafos de até 7 vértices, χ é calculado testando todas as colorações possíveis, e os algoritmos exatos precisam chegar ao mesmo valor.
- **Grafos com χ conhecido:** completos, ciclos pares e ímpares, bipartidos, rodas, árvores, grafos de Mycielski e grafos das rainhas.
- **Decisão × otimização:** o χ obtido pelas perguntas de decisão é igual ao do branch-and-bound.
- **DSATUR:** a coloração é sempre válida, usa no máximo Δ + 1 cores (Δ é o maior grau do grafo) e é ótima em grafos bipartidos.
- **Instâncias do DIMACS:** os grafos gerados têm o mesmo número de vértices e arestas publicado na coleção.

### 2. Rodar os experimentos

Os experimentos rodam direto com `java`, fora do Maven, para que o processo do Maven não interfira na medição de tempo:

```bash
./mvnw -q compile
java -cp target/classes paa.Main referencia   # ~30 s
java -cp target/classes paa.Main crescimento  # ~1 min
java -cp target/classes paa.Main comparacao   # ~15 min
java -cp target/classes paa.Main tudo         # os três, em sequência
```

Cada experimento grava um CSV na pasta `resultados/`, que é criada automaticamente. Os tempos indicados foram medidos num Intel i5-10210U.

| Experimento | O que faz | Arquivo |
|---|---|---|
| `referencia` | Roda os dois algoritmos em grafos clássicos do DIMACS com χ conhecido: myciel3 a myciel6 e queen5_5 a queen8_8. | `referencia.csv` |
| `crescimento` | Roda só a DSATUR em grafos aleatórios com n = 250, 500, …, 8.000 vértices e densidade 0,5, para medir o crescimento do tempo. | `crescimento.csv` |
| `comparacao` | Roda os dois algoritmos em grafos aleatórios com n = 10, 20, …, 100, densidades p = 0,1, 0,5 e 0,9, e 5 grafos por combinação. | `comparacao.csv` |

As primeiras linhas de cada CSV começam com `#` e descrevem a máquina (CPU, RAM, sistema operacional, JVM), o prazo e a fórmula usada para gerar as sementes.

### Colunas dos CSVs

| Coluna | Significado |
|---|---|
| `algoritmo` | `dsatur` ou `branch_and_bound`. |
| `repeticao` | Número da repetição (1 a 5) da execução sobre o mesmo grafo. |
| `tempo_ms` | Tempo do algoritmo, em milissegundos. |
| `cores` | Número de cores da coloração produzida. |
| `limitante_inferior` | Só no branch-and-bound: o tamanho da clique usada como limitante inferior, ou χ se `otimo=true`. |
| `nos` | Quantas colorações parciais o branch-and-bound visitou (0 na DSATUR). |
| `otimo` | `true` se o branch-and-bound provou que a coloração é ótima dentro do prazo. É sempre `false` na DSATUR, que não prova otimalidade. |

## Como funciona a medição

- **Os dois algoritmos recebem os mesmos grafos.** Cada grafo é gerado a partir de uma semente fixa (`1000000·n + 1000·round(100·p) + i`), então rodar de novo produz exatamente os mesmos grafos.
- **Só o algoritmo é cronometrado**, com `System.nanoTime()`. A geração do grafo e a conferência do resultado ficam fora da medição.
- **Toda coloração é conferida** pelo `Verificador`. Se alguma for inválida, o experimento para com erro.
- **Aquecimento:** antes de medir, os algoritmos rodam 2.000 vezes com o resultado descartado, para o compilador JIT da JVM otimizar o código.
- **Repetições:** cada algoritmo roda 5 vezes em cada grafo. O número de cores e de nós é sempre o mesmo, e as repetições servem só para tirar a média do tempo.
- **Prazo de 10 s no exato:** se estourar, a linha registra `otimo=false`, a melhor coloração encontrada até ali e o limitante inferior, e as repetições seguintes daquele grafo são puladas.

## Vocabulário

Os mesmos termos são usados no código, nos testes e no relatório.

**Problema**

- **Coloração própria:** uma cor (um inteiro de 1 a k) para cada vértice, de forma que vértices vizinhos nunca tenham a mesma cor.
- **k-coloração:** uma coloração própria com no máximo k cores. Um grafo que admite uma é **k-colorível**.
- **Número cromático (χ):** o menor k para o qual o grafo é k-colorível.
- **Versão de decisão:** "dados G e k, G é k-colorível?". É esta a versão que pertence a NP e que é NP-Completa.
- **Versão de otimização:** "qual é χ(G)?". É NP-Difícil e pode ser resolvida por meio da versão de decisão.
- **Certificado:** uma coloração apresentada como prova de que a resposta da versão de decisão é "sim". O verificador confere em tempo polinomial.

**Algoritmos**

- **Branch-and-bound:** o algoritmo exato. Colore um vértice por vez na ordem da DSATUR, descarta caminhos que não podem melhorar a melhor coloração conhecida e para quando ela atinge o limitante inferior.
- **DSATUR:** a heurística. A cada passo colore o vértice ainda sem cor com maior grau de saturação, com a menor cor permitida, sem nunca voltar atrás.
- **Grau de saturação:** quantas cores diferentes já aparecem nos vizinhos de um vértice.
- **Limitante inferior:** um valor abaixo do qual χ(G) com certeza não está. Aqui, o tamanho de uma clique (vértices todos ligados entre si) encontrada de forma gulosa.
- **Limitante superior:** o número de cores de uma coloração já conhecida; χ(G) não passa dele.
- **Nó:** uma coloração parcial visitada pelo branch-and-bound. Mede o trabalho do exato sem depender da máquina.
- **Prazo:** o tempo máximo de uma execução do branch-and-bound (10 s).
- **Gap:** quantas cores a DSATUR usou a mais que χ(G). Só é calculado quando o branch-and-bound terminou dentro do prazo.

**Experimentos**

- **Grafo aleatório G(n, p):** grafo com n vértices em que cada par de vértices vira aresta, de forma independente, com probabilidade p (a densidade esperada).
- **Instância:** um dos 5 grafos aleatórios gerados para o mesmo par (n, p), cada um com sua semente.
- **Instância de referência:** um grafo da coleção do DIMACS com χ publicado (myciel3–6, queen5_5–8_8), gerado no código a partir da sua definição matemática.
- **Execução:** uma rodada medida de um algoritmo sobre uma instância. Corresponde a uma linha do CSV.
- **Repetição:** uma das execuções do mesmo algoritmo sobre a mesma instância.

## Estrutura

```
src/main/java/paa/
    Grafo.java                 grafo imutável: listas de vizinhos + matriz de bits
    Coloracao.java             uma cor (1..k) por vértice
    Verificador.java           confere um certificado em O(n + m)
    Dsatur.java                heurística
    Clique.java                clique gulosa (limitante inferior)
    BuscaColoracao.java        backtracking em ordem DSATUR, usado pelos dois exatos
    BranchAndBound.java        exato, versão de otimização
    ResultadoExato.java        resultado do exato (coloração, limitante, nós, se é ótimo)
    DecisaoExata.java          exato, versão de decisão + redução otimização → decisão
    Gerador.java               grafos aleatórios G(n, p) com semente
    Construcoes.java           famílias com χ conhecido, Mycielski e rainhas
    InstanciaReferencia.java   instâncias do DIMACS
    LeitorDimacs.java          leitor de arquivos .col do DIMACS
    Experimentos.java          experimentos referencia, crescimento e comparacao
    Ambiente.java              descrição da máquina no topo dos CSVs
    Main.java                  ponto de entrada
src/test/java/paa/             testes JUnit 5
```
