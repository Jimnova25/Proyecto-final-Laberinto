package laberinto;

import java.util.List;

/** Grafo no dirigido del laberinto. Implementa DFS, BFS y Dijkstra (camino más corto). */
public class Grafo {
    private final Laberinto laberinto;
    private final Vertices vertices = new Vertices();

    public Grafo(Laberinto laberinto) {
        this.laberinto = laberinto;
        // TODO (Issue 5): construir vértices y arcos.
    }

    public Laberinto getLaberinto() { return laberinto; }

    /** Recorrido en profundidad. Devuelve los vértices en orden de procesamiento. */
    public List<Vertice> DFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }

    /** Recorrido en anchura. Devuelve los vértices en orden de procesamiento. */
    public List<Vertice> BFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }

    /** Dijkstra. Devuelve los vértices en el orden en que se fijan definitivamente. */
    public List<Vertice> caminoMasCorto() {
        throw new UnsupportedOperationException("Pendiente (Issue 7)");
    }
}
