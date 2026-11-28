package laberinto;

import java.util.List;

/** Presentación en consola de la exploración y de las soluciones. */
public class Visualizador {
    private final Grafo grafo;

    public Visualizador(Grafo grafo) {
        this.grafo = grafo;
    }

    /** Muestra paso a paso la lista de visita devuelta por un algoritmo. */
    public void despliegaLaberinto(List<Vertice> ordenVisita) {
        throw new UnsupportedOperationException("Pendiente (Issue 8)");
    }

    /** Opción 5: muestra DFS, BFS y Dijkstra sin animación. */
    public void mostrarTresSoluciones() {
        throw new UnsupportedOperationException("Pendiente (Issue 9)");
    }
}
