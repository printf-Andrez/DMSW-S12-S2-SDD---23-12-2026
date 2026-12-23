# Taller SDD · Reservas de laboratorios

Repositorio plantilla del taller de Spec-Driven Development (Desarrollo y Mantenimiento de Software).

En SDD la **especificación es la fuente de verdad**: primero se escribe qué debe hacer el sistema, con criterios verificables, y después las pruebas y el código que lo cumplen.

## Estructura

| Carpeta o archivo | Qué contiene |
| --- | --- |
| `especificacion/constitucion.md` | Principios que todo el proyecto debe cumplir |
| `especificacion/HU-01-reservar/` | Ejemplo completo: `spec.md`, `plan.md` y `tareas.md` |
| `especificacion/plantillas/` | Plantillas para la HU-02 y para su archivo de pruebas |
| `src/main/java/reservas/` | Código: `Reserva` y `ServicioReservas` |
| `src/test/java/reservas/` | Pruebas JUnit; cada una indica qué criterio verifica (`// Verifica: CA-xx`) |
| `herramientas/` | Programas del pipeline (no se modifican) |

## El pipeline (`.github/workflows/pipeline-sdd.yml`)

1. **Analizar especificación**: sin preguntas abiertas, criterios con la forma Dado/cuando/entonces y tareas que cubren cada criterio.
2. **Pruebas y trazabilidad**: ejecuta JUnit y une cada criterio con sus pruebas.
3. **Publicar especificación viva**: publica en GitHub Pages qué criterios se cumplen.

## Primera vez

1. **Use this template → Create a new repository** (público).
2. **Settings → Pages → Build and deployment → Source: GitHub Actions**.
3. **Actions → Pipeline SDD → Run workflow**.
