import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Benchmark {
    private static final int[] TAMANHOS = {100, 200, 500};
    private static final int AQUECIMENTO = 10;
    private static final int REPETICOES_MEMORIA = 5;
    private static final int ORIGEM = 0; // vertice 1 no arquivo .gr
    private static final long SEMENTE = 42;
    private static final String[] ALGORITMOS = {
            "Dijkstra", "Dijkstra", "Bellman-Ford", "Bellman-Ford"
    };
    private static final String[] REPRESENTACOES = {"LA", "MA", "LA", "MA"};

    private static final List<GarbageCollectorMXBean> GCS = ManagementFactory.getGarbageCollectorMXBeans();
    private static final com.sun.management.ThreadMXBean ALOCACAO = configurarAlocacao();

    public static void main(String[] args) throws Exception {
        if (args.length > 3) {
            throw new IllegalArgumentException("Uso: java Benchmark [pasta_grafos] [pasta_saida] [repeticoes]");
        }
        Path entrada = Path.of(args.length > 0 ? args[0] : "entradas/oficiais");
        Path saida = args.length > 1 ? Path.of(args[1]) : Path.of("resultados",
                "execucao_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")));
        int repeticoes = args.length > 2 ? Integer.parseInt(args[2]) : 10;
        if (repeticoes < 10) {
            throw new IllegalArgumentException("O TP2 exige no minimo 10 repeticoes.");
        }

        if (!MemoriaGrafo.disponivel()) {
            throw new IllegalStateException("Execute usando executar.bat benchmark ou ./executar.sh benchmark.");
        }
        List<Path> arquivos = arquivosEsperados(entrada);
        // Nao sobrescreve uma coleta anterior.
        Files.createDirectories(saida.toAbsolutePath().getParent());
        Files.createDirectory(saida);
        escreverAmbiente(saida, repeticoes);
        int total = 0;
        Random random = new Random(SEMENTE);

        try (BufferedWriter resultados = criarCSV(saida, "resultados.csv");
                BufferedWriter grafos = criarCSV(saida, "grafos.csv");
                BufferedWriter memoria = criarCSV(saida, "memoria_grafos.csv")) {
            linha(resultados, "arquivo,vertices,arestas_nominais,arestas_efetivas,densidade_nominal,"
                    + "densidade_efetiva,algoritmo,representacao,repeticao,ordem,origem_java,"
                    + "tempo_ns,tempo_ms,bytes_alocados_algoritmo,gc_durante,vertices_alcancados,checksum_distancias");
            linha(grafos, "arquivo,vertices,arestas_nominais,arestas_efetivas,paralelas_removidas,"
                    + "densidade_nominal,densidade_efetiva,peso_minimo_original,peso_maximo_original,sha256_original");
            linha(memoria, "arquivo,vertices,arestas_nominais,arestas_efetivas,densidade_nominal,"
                    + "densidade_efetiva,representacao,repeticao,memoria_grafo_estimada_bytes");

            for (Path arquivo : arquivos) {
                LeitorExperimento.Dados dados = LeitorExperimento.ler(arquivo);
                conferirConfiguracao(arquivo, dados);
                String nome = arquivo.getFileName().toString();
                linha(grafos, String.format(Locale.ROOT, "%s,%d,%d,%d,%d,%.6f,%.6f,%.1f,%.1f,%s",
                        nome, dados.vertices, dados.arestasNominais, dados.arestasEfetivas,
                        dados.paralelasRemovidas(), dados.densidadeNominal(), dados.densidadeEfetiva(),
                        dados.pesoMinimo, dados.pesoMaximo, sha256(arquivo)));
                System.out.printf(Locale.ROOT,
                        "%s: V=%d; E nominal=%d; E efetivo=%d; D efetiva=%.4f%n",
                        nome, dados.vertices, dados.arestasNominais, dados.arestasEfetivas,
                        dados.densidadeEfetiva());

                medirTempos(nome, dados, resultados, repeticoes, random);
                total += 4 * repeticoes;
                resultados.flush();
                grafos.flush();
                System.out.println("  Tempos coletados: " + total + "/" + (60 * repeticoes));

            }

            // Segunda fase: perfila memoria somente DEPOIS de todos os tempos.
            // Reflexao e heap auxiliar do perfilador nao afetam o cronometro.
            for (Path arquivo : arquivos) {
                LeitorExperimento.Dados dados = LeitorExperimento.ler(arquivo);
                medirMemoria(arquivo.getFileName().toString(), dados, memoria);
                memoria.flush();
                System.out.println("  Memoria coletada: " + arquivo.getFileName());
            }
        }

        Files.writeString(saida.resolve("CONCLUIDO.txt"), "Execucoes medidas de tempo: " + total
                + "\nAmostras de memoria dos grafos: " + (arquivos.size() * 2 * REPETICOES_MEMORIA)
                + "\nConcluido em UTC: " + Instant.now() + "\n", StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW);
        System.out.println("Benchmark concluido: " + total + " execucoes medidas.");
        System.out.println("Resultados: " + saida.toAbsolutePath());
    }

    private static List<Path> arquivosEsperados(Path entrada) throws IOException {
        List<Path> arquivos = new ArrayList<>();
        for (int n : TAMANHOS) {
            for (int d = 1; d <= 5; d++) {
                int e = n * (n - 1) * d / 5;
                Path arquivo = entrada.resolve("sample" + n + "-" + e + ".gr");
                if (!Files.isRegularFile(arquivo)) {
                    throw new IOException("Arquivo oficial ausente: " + arquivo);
                }
                arquivos.add(arquivo);
            }
        }
        return arquivos;
    }

    private static void conferirConfiguracao(Path arquivo, LeitorExperimento.Dados d)
            throws IOException {
        String esperado = "sample" + d.vertices + "-" + d.arestasNominais + ".gr";
        if (!arquivo.getFileName().toString().equals(esperado)) {
            throw new IOException("Cabecalho nao corresponde a configuracao: " + arquivo);
        }
    }

    private static void medirTempos(String nome, LeitorExperimento.Dados dados,
            BufferedWriter csv, int repeticoes, Random random) throws IOException {
        IGraph la = dados.construir(false);
        IGraph ma = dados.construir(true);
        if (la.numEdges() != dados.arestasEfetivas || ma.numEdges() != dados.arestasEfetivas) {
            throw new IllegalStateException("Representacoes divergentes.");
        }

        double[] esperado = Dijkstra.executar(la, ORIGEM).getDistancias();
        int alcancados = 0;
        for (double d : esperado) if (Double.isFinite(d)) alcancados++;
        int checksum = Arrays.hashCode(esperado);

        List<Integer> ordem = new ArrayList<>(Arrays.asList(0, 1, 2, 3));

        // Aquece todas as quatro combinacoes para este grafo.
        for (int rep = 0; rep < AQUECIMENTO; rep++) {
            Collections.shuffle(ordem, random);
            for (int c : ordem) {
                validar(executar(c, la, ma), esperado);
            }
        }

        for (int rep = 1; rep <= repeticoes; rep++) {
            // Randomiza a ordem a cada rodada, com semente fixa.
            Collections.shuffle(ordem, random);
            for (int pos = 0; pos < ordem.size(); pos++) {
                int c = ordem.get(pos);
                long gcAntes = totalGC();
                long bytesAntes = bytesAlocados();
                long inicio = System.nanoTime();
                ResultadoCaminhos r = executar(c, la, ma);
                long tempo = System.nanoTime() - inicio;
                long bytesDepois = bytesAlocados();
                long gcDepois = totalGC();

                // Verifica o resultado e escreve o CSV fora da medicao.
                validar(r, esperado);
                String bytes = bytesAntes < 0 || bytesDepois < bytesAntes
                        ? "" : Long.toString(bytesDepois - bytesAntes);
                linha(csv, prefixo(nome, dados) + String.format(Locale.ROOT,
                        ",%s,%s,%d,%d,%d,%d,%.6f,%s,%d,%d,%d",
                        ALGORITMOS[c], REPRESENTACOES[c], rep, pos + 1, ORIGEM,
                        tempo, tempo / 1_000_000.0, bytes, gcDepois - gcAntes,
                        alcancados, checksum));
            }
        }
    }

    private static ResultadoCaminhos executar(int c, IGraph la, IGraph ma) {
        IGraph g = c % 2 == 0 ? la : ma;
        return c < 2 ? Dijkstra.executar(g, ORIGEM) : BellmanFord.executar(g, ORIGEM);
    }

    private static void validar(ResultadoCaminhos r, double[] esperado) {
        if (r.temCicloNegativo() || !Arrays.equals(r.getDistancias(), esperado)) {
            throw new IllegalStateException("Distancias divergentes entre os algoritmos/representacoes.");
        }
    }

    private static void medirMemoria(String nome, LeitorExperimento.Dados dados,
            BufferedWriter csv) throws IOException {
        for (int rep = 1; rep <= REPETICOES_MEMORIA; rep++) {
            // Alterna a ordem e constroi novos grafos para cada amostra.
            for (int pos = 0; pos < 2; pos++) {
                boolean matriz = (rep + pos) % 2 == 0;
                IGraph g = dados.construir(matriz);
                long bytes = MemoriaGrafo.tamanho(g);
                linha(csv, prefixo(nome, dados) + String.format(Locale.ROOT,
                        ",%s,%d,%d", matriz ? "MA" : "LA", rep, bytes));
            }
        }
    }

    private static com.sun.management.ThreadMXBean configurarAlocacao() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean) {
            com.sun.management.ThreadMXBean b = (com.sun.management.ThreadMXBean) bean;
            if (b.isThreadAllocatedMemorySupported()) {
                try {
                    if (!b.isThreadAllocatedMemoryEnabled()) b.setThreadAllocatedMemoryEnabled(true);
                    return b;
                } catch (UnsupportedOperationException | SecurityException e) {
                    // JVM sem suporte: coluna fica vazia.
                }
            }
        }
        return null;
    }

    private static long bytesAlocados() {
        return ALOCACAO == null ? -1 : ALOCACAO.getCurrentThreadAllocatedBytes();
    }

    private static long totalGC() {
        long total = 0;
        for (GarbageCollectorMXBean gc : GCS) {
            long c = gc.getCollectionCount();
            if (c >= 0) total += c;
        }
        return total;
    }

    private static String prefixo(String nome, LeitorExperimento.Dados d) {
        return String.format(Locale.ROOT, "%s,%d,%d,%d,%.6f,%.6f",
                nome, d.vertices, d.arestasNominais, d.arestasEfetivas,
                d.densidadeNominal(), d.densidadeEfetiva());
    }

    private static BufferedWriter criarCSV(Path dir, String nome) throws IOException {
        return Files.newBufferedWriter(dir.resolve(nome), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
    }

    private static void linha(BufferedWriter csv, String texto) throws IOException {
        csv.write(texto);
        csv.newLine();
    }

    private static String sha256(Path arquivo) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(arquivo)));
    }

    private static void escreverAmbiente(Path dir, int repeticoes) throws IOException {
        String cpu = System.getenv("PROCESSOR_IDENTIFIER");
        if (cpu == null && Files.isReadable(Path.of("/proc/cpuinfo"))) {
            try (var linhas = Files.lines(Path.of("/proc/cpuinfo"))) {
                cpu = linhas.filter(s -> s.startsWith("model name")).findFirst().orElse("Nao informado");
            }
        }
        String texto = "Inicio UTC: " + Instant.now()
                + "\nSistema: " + System.getProperty("os.name") + " " + System.getProperty("os.version")
                + "\nArquitetura: " + System.getProperty("os.arch")
                + "\nCPU: " + (cpu == null ? "Nao informado" : cpu)
                + "\nProcessadores logicos disponiveis a JVM: " + Runtime.getRuntime().availableProcessors()
                + "\nJava: " + System.getProperty("java.version")
                + "\nJVM: " + System.getProperty("java.vm.name")
                + "\nArgumentos JVM: " + ManagementFactory.getRuntimeMXBean().getInputArguments()
                + "\nHeap maximo bytes: " + Runtime.getRuntime().maxMemory()
                + "\nGCs: " + GCS.stream().map(GarbageCollectorMXBean::getName).toList()
                + "\nAquecimentos por combinacao: " + AQUECIMENTO
                + "\nRepeticoes medidas por combinacao: " + repeticoes
                + "\nAmostras de memoria por grafo/representacao: " + REPETICOES_MEMORIA
                + "\nOrigem Java: " + ORIGEM + " (arquivo: 1)"
                + "\nSemente de ordem: " + SEMENTE
                + "\nAlocacao por thread disponivel: " + (ALOCACAO != null)
                + "\nMemoria dos grafos: Instrumentation.getObjectSize, soma de objetos unicos alcancaveis. Artefatos do perfilador excluidos."
                + "\nNormalizacao: menor peso por par dirigido, todas as arestas originais preservadas nos .gr.\n"
                + "Fonte: RandomGraphSamples.zip, link da pagina 3 do enunciado TP2.\n";
        Files.writeString(dir.resolve("ambiente.txt"), texto, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW);
    }
}
