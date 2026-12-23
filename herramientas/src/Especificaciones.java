import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Lee las carpetas de especificacion/ (una por historia de usuario). */
public class Especificaciones {

    public static final Path RAIZ = Path.of("especificacion");
    static final Pattern CRITERIO = Pattern.compile("\\*\\*(CA-\\d+)\\s*·\\s*([^*]+?)\\.?\\*\\*(.*)");

    /** Carpetas de historias de usuario (se excluye plantillas/). */
    public static List<Path> historias() throws IOException {
        List<Path> lista = new ArrayList<>();
        try (Stream<Path> s = Files.list(RAIZ)) {
            s.filter(Files::isDirectory)
             .filter(p -> !p.getFileName().toString().equals("plantillas"))
             .sorted()
             .forEach(lista::add);
        }
        return lista;
    }

    public static List<String> lineas(Path archivo) throws IOException {
        return Files.exists(archivo) ? Files.readAllLines(archivo, StandardCharsets.UTF_8) : List.of();
    }

    /** Título de la historia: la primera línea que empieza con "# ". */
    public static String titulo(Path carpeta) throws IOException {
        for (String l : lineas(carpeta.resolve("spec.md"))) {
            if (l.startsWith("# ")) {
                return l.substring(2).trim();
            }
        }
        return carpeta.getFileName().toString();
    }

    /** Criterios de aceptación: id -> {título, texto completo}. */
    public static Map<String, String[]> criterios(Path carpeta) throws IOException {
        Map<String, String[]> mapa = new LinkedHashMap<>();
        for (String l : lineas(carpeta.resolve("spec.md"))) {
            Matcher m = CRITERIO.matcher(l);
            if (m.find()) {
                mapa.put(m.group(1), new String[] {m.group(2).trim(), m.group(3).trim()});
            }
        }
        return mapa;
    }
}
