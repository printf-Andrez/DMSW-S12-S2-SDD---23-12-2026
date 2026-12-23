import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * ETAPA 2 · Pruebas y trazabilidad.
 * Une cada criterio de aceptación (CA-xx) con las pruebas que lo verifican y con su resultado,
 * y genera la "especificación viva": una página que muestra qué criterios ya se cumplen.
 * Uso: java Trazabilidad <código de salida de mvn test>
 */
public class Trazabilidad {

    static final Pattern METODO = Pattern.compile("public\\s+void\\s+(\\w+)\\s*\\(");
    static final Pattern VERIFICA = Pattern.compile("Verifica:\\s*(CA-\\d+(?:\\s*,\\s*CA-\\d+)*)");

    public static void main(String[] args) throws Exception {
        int salidaMaven = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        Map<String, List<String>> pruebasPorCriterio = leerPruebas();
        Map<String, String[]> resultados = leerResultados();   // "Clase.metodo" -> {estado, mensaje}
        boolean hayResultados = !resultados.isEmpty();

        Resumen r = new Resumen();
        r.linea("## Etapa 2 · Pruebas y trazabilidad");
        if (!hayResultados) {
            r.linea("**Las pruebas no se ejecutaron: el código no compila.** Revisa el log del paso \"Ejecutar pruebas\" para ver la línea del error.");
        }
        r.tabla("| Criterio | Descripción | Pruebas | Estado |", "| --- | --- | --- | --- |");

        int total = 0, cumplidos = 0;
        StringBuilder secciones = new StringBuilder();
        for (Path hu : Especificaciones.historias()) {
            Map<String, String[]> criterios = Especificaciones.criterios(hu);
            StringBuilder filas = new StringBuilder();
            int cumplidosHu = 0;
            for (Map.Entry<String, String[]> c : criterios.entrySet()) {
                total++;
                String id = c.getKey();
                List<String> pruebas = pruebasPorCriterio.getOrDefault(id, List.of());
                String estado;
                if (pruebas.isEmpty()) {
                    estado = "SIN PRUEBA";
                } else if (!hayResultados) {
                    estado = "NO EJECUTADA";
                } else {
                    estado = "CUMPLE";
                    for (String p : pruebas) {
                        String[] res = resultados.get(p);
                        if (res == null) {
                            estado = "NO EJECUTADA";
                        } else if (!res[0].equals("PASA")) {
                            estado = "NO CUMPLE";
                            break;
                        }
                    }
                }
                if (estado.equals("CUMPLE")) {
                    cumplidos++;
                    cumplidosHu++;
                }
                String nombres = pruebas.isEmpty() ? "—" : String.join(", ", pruebas);
                r.linea("| " + id + " | " + c.getValue()[0] + " | " + nombres + " | " + estado + " |");
                filas.append("<tr><td><b>").append(id).append("</b></td><td><b>").append(html(c.getValue()[0]))
                     .append(".</b> ").append(html(c.getValue()[1])).append("</td><td class='p'>")
                     .append(html(nombres).replace(", ", "<br>")).append("</td><td><span class='e ")
                     .append(estado.toLowerCase().replace(' ', '-')).append("'>").append(estado).append("</span></td></tr>\n");
            }
            secciones.append(seccionHtml(hu, filas.toString(), cumplidosHu, criterios.size()));
        }

        List<String> otrasFallas = new ArrayList<>();
        for (Map.Entry<String, String[]> e : resultados.entrySet()) {
            boolean etiquetada = pruebasPorCriterio.values().stream().anyMatch(l -> l.contains(e.getKey()));
            if (!e.getValue()[0].equals("PASA") && !etiquetada) {
                otrasFallas.add(e.getKey() + ": " + e.getValue()[1]);
            }
        }
        r.linea("");
        r.linea("**Criterios cumplidos: " + cumplidos + " de " + total + ".**");
        for (Map.Entry<String, String[]> e : resultados.entrySet()) {
            if (!e.getValue()[0].equals("PASA")) {
                r.linea("- Prueba `" + e.getKey() + "` falla: " + e.getValue()[1]);
            }
        }
        r.publicar();

        escribirSitio(secciones.toString(), cumplidos, total);
        boolean ok = cumplidos == total && otrasFallas.isEmpty() && salidaMaven == 0;
        if (!ok) {
            System.exit(1);
        }
    }

    /** Recorre src/test/java y asocia cada "Verifica: CA-xx" con la prueba (Clase.metodo) donde aparece. */
    static Map<String, List<String>> leerPruebas() throws Exception {
        Map<String, List<String>> mapa = new LinkedHashMap<>();
        Path raiz = Path.of("src", "test", "java");
        if (!Files.exists(raiz)) {
            return mapa;
        }
        List<Path> archivos;
        try (Stream<Path> s = Files.walk(raiz)) {
            archivos = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
        for (Path a : archivos) {
            String clase = a.getFileName().toString().replace(".java", "");
            String metodo = null;
            for (String l : Files.readAllLines(a, StandardCharsets.UTF_8)) {
                Matcher m = METODO.matcher(l);
                if (m.find()) {
                    metodo = m.group(1);
                }
                Matcher v = VERIFICA.matcher(l);
                if (v.find() && metodo != null) {
                    for (String id : v.group(1).split("\\s*,\\s*")) {
                        mapa.computeIfAbsent(id.trim(), k -> new ArrayList<>()).add(clase + "." + metodo);
                    }
                }
            }
        }
        return mapa;
    }

    /** Lee los informes XML de JUnit que deja Maven en target/surefire-reports. */
    static Map<String, String[]> leerResultados() throws Exception {
        Map<String, String[]> mapa = new LinkedHashMap<>();
        File dir = new File("target/surefire-reports");
        File[] xmls = dir.listFiles((d, n) -> n.startsWith("TEST-") && n.endsWith(".xml"));
        if (xmls == null) {
            return mapa;
        }
        for (File x : xmls) {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(x);
            NodeList casos = doc.getElementsByTagName("testcase");
            for (int i = 0; i < casos.getLength(); i++) {
                Element c = (Element) casos.item(i);
                String clase = c.getAttribute("classname");
                clase = clase.substring(clase.lastIndexOf('.') + 1);
                String estado = "PASA", mensaje = "";
                for (String tag : new String[] {"failure", "error"}) {
                    NodeList f = c.getElementsByTagName(tag);
                    if (f.getLength() > 0) {
                        estado = "FALLA";
                        mensaje = ((Element) f.item(0)).getAttribute("message");
                        if (mensaje.isBlank()) {
                            mensaje = ((Element) f.item(0)).getAttribute("type");
                        }
                    }
                }
                mapa.put(clase + "." + c.getAttribute("name"), new String[] {estado, mensaje});
            }
        }
        return mapa;
    }

    static String seccionHtml(Path hu, String filas, int cumplidos, int total) throws Exception {
        String historia = "";
        for (String l : Especificaciones.lineas(hu.resolve("spec.md"))) {
            if (l.startsWith("**Como**")) {
                historia = html(l).replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
            }
        }
        List<String> tareas = Especificaciones.lineas(hu.resolve("tareas.md"));
        long t = tareas.stream().filter(l -> l.trim().startsWith("- [")).count();
        long h = tareas.stream().filter(l -> l.trim().toLowerCase().startsWith("- [x]")).count();
        int pct = total == 0 ? 0 : 100 * cumplidos / total;
        return "<section><h2>" + html(Especificaciones.titulo(hu)) + "</h2><p class='hu'>" + historia + "</p>"
                + "<p class='avance'>Criterios cumplidos: <b>" + cumplidos + " de " + total + "</b> · Tareas hechas: <b>"
                + h + " de " + t + "</b></p><div class='barra'><div style='width:" + pct + "%'></div></div>"
                + "<table><tr><th>Criterio</th><th>Qué debe pasar</th><th>Pruebas</th><th>Estado</th></tr>"
                + filas + "</table></section>\n";
    }

    static void escribirSitio(String secciones, int cumplidos, int total) throws Exception {
        String fecha = ZonedDateTime.now(ZoneId.of("America/Guayaquil")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String commit = System.getenv().getOrDefault("GITHUB_SHA", "local");
        commit = commit.length() > 7 ? commit.substring(0, 7) : commit;
        String pagina = """
            <!DOCTYPE html><html lang="es"><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Especificación viva · Reservas de laboratorios</title>
            <style>
             body{font-family:Calibri,Arial,sans-serif;max-width:980px;margin:32px auto;padding:0 16px;color:#111;font-size:17px}
             h1{margin-bottom:4px} .meta{color:#555;margin-top:0}
             section{margin-top:32px} .hu{background:#DEEBF7;padding:12px 16px;border-radius:8px}
             table{border-collapse:collapse;width:100%%;margin-top:12px} th,td{border:1px solid #ccc;padding:8px;text-align:left;vertical-align:top}
             th{background:#BDD7EE} td.p{font-family:Consolas,monospace;font-size:14px}
             .e{font-weight:bold;padding:2px 8px;border-radius:10px;white-space:nowrap}
             .cumple{background:#d7f0dd;color:#1b6b34} .no-cumple{background:#f8d7da;color:#8a1020}
             .sin-prueba{background:#fff0c2;color:#7a5200} .no-ejecutada{background:#e4e4e4;color:#333}
             .barra{background:#e4e4e4;border-radius:6px;height:12px} .barra div{background:#2683C6;height:12px;border-radius:6px}
            </style></head><body>
            <h1>Especificación viva · Reservas de laboratorios</h1>
            <p class="meta">Criterios cumplidos en total: <b>%d de %d</b> · Actualizado el %s (hora de Ecuador) · commit %s</p>
            %s
            </body></html>
            """.formatted(cumplidos, total, fecha, commit, secciones);
        Path salida = Path.of("target", "especificacion-viva", "index.html");
        Files.createDirectories(salida.getParent());
        Files.writeString(salida, pagina, StandardCharsets.UTF_8);
    }

    static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
