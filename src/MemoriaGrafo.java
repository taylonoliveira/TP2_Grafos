import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

// Agente Java: estima o tamanho dos objetos reais da estrutura do grafo.
// Nao usa diferenca do heap total, que pode variar por causa do GC.
public class MemoriaGrafo {
    private static Instrumentation instrumentacao;

    // Chamado pela JVM antes de main quando se usa -javaagent.
    public static void premain(String argumentos, Instrumentation inst) {
        instrumentacao = inst;
        // Permite ler as referencias internas de ArrayList e String.
        // A abertura vale apenas para o modulo deste programa nesta JVM.
        inst.redefineModule(Object.class.getModule(), Set.of(), Map.of(),
                Map.of("java.util", Set.of(MemoriaGrafo.class.getModule()),
                       "java.lang", Set.of(MemoriaGrafo.class.getModule())),
                Set.of(), Map.of());
    }

    public static boolean disponivel() {
        return instrumentacao != null;
    }

    public static long tamanho(IGraph grafo) {
        if (!disponivel()) {
            throw new IllegalStateException("Execute o benchmark com -javaagent:memoria-agent.jar.");
        }
        long total = 0;
        // Identidade, nao equals: o mesmo objeto Edge e compartilhado
        // entre a lista geral de arestas e a representacao de adjacencia.
        IdentityHashMap<Object, Boolean> vistos = new IdentityHashMap<>();
        ArrayDeque<Object> pendentes = new ArrayDeque<>();
        adicionar(grafo, vistos, pendentes);

        while (!pendentes.isEmpty()) {
            Object objeto = pendentes.removeLast();
            total += instrumentacao.getObjectSize(objeto);
            Class<?> classe = objeto.getClass();

            if (classe.isArray()) {
                if (objeto instanceof Object[]) {
                    for (Object item : (Object[]) objeto) {
                        adicionar(item, vistos, pendentes);
                    }
                }
            } else {
                // Campos de referencia (incluindo arrays internos).
                for (Class<?> c = classe; c != null; c = c.getSuperclass()) {
                    for (Field campo : c.getDeclaredFields()) {
                        if (Modifier.isStatic(campo.getModifiers())
                                || campo.getType().isPrimitive()) continue;
                        try {
                            campo.setAccessible(true);
                            adicionar(campo.get(objeto), vistos, pendentes);
                        } catch (IllegalAccessException e) {
                            throw new IllegalStateException("Nao foi possivel medir " + campo, e);
                        }
                    }
                }
            }
        }
        return total;
    }

    private static void adicionar(Object o, IdentityHashMap<Object, Boolean> vistos,
            ArrayDeque<Object> pendentes) {
        // GraphType e uma constante compartilhada pela JVM, nao uma
        // alocacao propria da estrutura. Campos static tambem sao ignorados.
        if (o != null && !(o instanceof Enum<?>) && vistos.put(o, Boolean.TRUE) == null) {
            pendentes.add(o);
        }
    }
}
