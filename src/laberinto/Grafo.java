package laberinto;

import java.util.List;


public class Grafo {
    private final Laberinto laberinto;
    private final Vertices vertices = new Vertices();

    public Grafo(Laberinto laberinto) {
        this.laberinto = laberinto;

    }

    public Laberinto getLaberinto() { return laberinto; }


    public List<Vertice> DFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }


    public List<Vertice> BFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }

    
    public List<Vertice> caminoMasCorto() {
        throw new UnsupportedOperationException("Pendiente (Issue 7)");
    }
}
