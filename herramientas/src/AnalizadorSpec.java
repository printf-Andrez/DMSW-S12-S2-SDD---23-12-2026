import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ETAPA 1 · Analizar la especificación (como /speckit.analyze).
 * Revisa que cada historia esté completa, sin preguntas abiertas, con criterios verificables
 * y que las tareas cubran todos los criterios. No ejecuta código Java del proyecto.
 */
public class AnalizadorSpec {

    public static void main(String[] args) throws Exception {
        List<String> errores = new ArrayList<>();
        Resumen r = new Resumen();
        r.linea("## Etapa 1 · Análisis de la especificación");
        if (!Files.exists(Especificaciones.RAIZ.resolve("constitucion.md"))) {
            errores.add("Falta especificacion/constitucion.md");
        }
        Map<String, String> idsVistos = new HashMap<>();
        r.tabla("| Historia | spec.md | plan.md | tareas.md | Criterios | Tareas hechas |", "| --- | --- | --- | --- | --- | --- |");
        for (Path hu : Especificaciones.historias()) {
            String nombre = hu.getFileName().toString();
            int antes = errores.size();
            String[] estados = new String[3];
            String[] archivos = {"spec.md", "plan.md", "tareas.md"};
            for (int i = 0; i < 3; i++) {
                Path a = hu.resolve(archivos[i]);
                if (!Files.exists(a)) {
                    errores.add(nombre + ": falta el archivo " + archivos[i]);
                    estados[i] = "falta";
                    continue;
                }
                int pendientes = 0;
                List<String> ls = Especificaciones.lineas(a);
                for (int n = 0; n < ls.size(); n++) {
                    String l = ls.get(n);
                    if (l.contains("[NECESITA ACLARACIÓN")) {
                        pendientes++;
                        errores.add(nombre + "/" + archivos[i] + " línea " + (n + 1) + ": pregunta abierta → "
                                + l.trim().replace("[NECESITA ACLARACIÓN:", "").replace("]", "").trim());
                    } else if (l.contains("[COMPLETAR")) {
                        pendientes++;
                        errores.add(nombre + "/" + archivos[i] + " línea " + (n + 1) + ": falta completar");
                    }
                }
                estados[i] = pendientes == 0 ? "completo" : pendientes + " pendientes";
            }

            List<String> spec = Especificaciones.lineas(hu.resolve("spec.md"));
            String todo = String.join("\n", spec);
            if (!(todo.contains("**Como**") && todo.contains("**quiero**") && todo.contains("**para**"))) {
                errores.add(nombre + "/spec.md: la historia debe tener la forma **Como** ... **quiero** ... **para** ...");
            }
            Map<String, String[]> criterios = Especificaciones.criterios(hu);
            if (criterios.isEmpty()) {
                errores.add(nombre + "/spec.md: no tiene criterios de aceptación con la forma **CA-xx · Título.**");
            }
            for (Map.Entry<String, String[]> c : criterios.entrySet()) {
                String id = c.getKey();
                if (idsVistos.containsKey(id)) {
                    errores.add(id + " está repetido en " + idsVistos.get(id) + " y " + nombre);
                }
                idsVistos.put(id, nombre);
                String texto = c.getValue()[1].toLowerCase();
                if (!(texto.contains("dado") && texto.contains("cuando") && texto.contains("entonces"))) {
                    errores.add(nombre + ": " + id + " no es verificable; debe decir Dado ..., cuando ..., entonces ...");
                }
            }
            List<String> tareas = Especificaciones.lineas(hu.resolve("tareas.md"));
            String textoTareas = String.join("\n", tareas);
            for (String id : criterios.keySet()) {
                if (!textoTareas.contains(id)) {
                    errores.add(nombre + "/tareas.md: ninguna tarea menciona " + id);
                }
            }
            long total = tareas.stream().filter(l -> l.trim().startsWith("- [")).count();
            long hechas = tareas.stream().filter(l -> l.trim().startsWith("- [x]") || l.trim().startsWith("- [X]")).count();
            r.linea("| " + nombre + " | " + estados[0] + " | " + estados[1] + " | " + estados[2] + " | "
                    + criterios.size() + " | " + hechas + " de " + total + " |");
            if (errores.size() == antes) {
                // historia sin errores
            }
        }
        r.linea("");
        if (errores.isEmpty()) {
            r.linea("**Resultado: la especificación está completa y es consistente. El pipeline continúa.**");
            r.publicar();
            return;
        }
        r.linea("**Resultado: hay " + errores.size() + " problemas en la especificación. Se corrigen antes de implementar.**");
        for (String e : errores.subList(0, Math.min(errores.size(), 25))) {
            r.linea("- " + e);
        }
        r.publicar();
        System.exit(1);
    }
}
