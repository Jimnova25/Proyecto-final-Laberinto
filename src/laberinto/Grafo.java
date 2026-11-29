//Hecho por Angel Daniel Valdez Robles y Jim Dylan Peraza Gamez
package laberinto;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
public class Grafo {
    private static final int[] DF = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};
    private final Laberinto laberinto;
    private final Vertices vertices = new Vertices();
    private final Hashtable<Integer, LinkedList<Arcos>> adyacencia = new Hashtable<>();
    private final Vertice entrada;
    private final Vertice salida;
    private int numeroArcos;

    private Resultado resultadoDFS;
    private Resultado resultadoBFS;
    private Resultado resultadoDijkstra;
    private Resultado ultimoResultado;

    public Grafo(Laberinto laberinto) {
        this.laberinto = laberinto;
        construir();
        this.entrada = vertices.obtener(idDe(laberinto.getFilaEntrada(), laberinto.getColumnaEntrada()));
        this.salida = vertices.obtener(idDe(laberinto.getFilaSalida(), laberinto.getColumnaSalida()));
    }

    private int idDe(int fila, int columna) {
        return fila * laberinto.getColumnas() + columna;
    }
    private void construir() {
        // 1) Un vértice por cada posición transitable.
        for (int f = 0; f < laberinto.getFilas(); f++) {
            for (int c = 0; c < laberinto.getColumnas(); c++) {
                if (laberinto.esTransitable(f, c)) {
                    Vertice v = new Vertice(idDe(f, c), f, c);
                    vertices.agregar(v);
                    adyacencia.put(v.getId(), new LinkedList<>());
                }
            }
        }

        int extremos = 0;
        for (int f = 0; f < laberinto.getFilas(); f++) {
            for (int c = 0; c < laberinto.getColumnas(); c++) {
                if (!laberinto.esTransitable(f, c)) continue;
                Vertice v = vertices.obtener(idDe(f, c));
                for (int d = 0; d < 4; d++) {
                    int nf = f + DF[d];
                    int nc = c + DC[d];
                    if (laberinto.esTransitable(nf, nc)) {
                        Vertice u = vertices.obtener(idDe(nf, nc));
                        adyacencia.get(v.getId()).add(new Arcos(v, u, 1));
                        extremos++;
                    }
                }
            }
        }
        numeroArcos = extremos / 2;
    }

    public Laberinto getLaberinto() { return laberinto; }
    public Vertices getVertices() { return vertices; }
    public Vertice getEntrada() { return entrada; }
    public Vertice getSalida() { return salida; }
    public int getNumeroVertices() { return vertices.tamano(); }
    public int getNumeroArcos() { return numeroArcos; }

    public List<Arcos> getAdyacentes(Vertice vertice) {
        return Collections.unmodifiableList(adyacencia.get(vertice.getId()));
    }

    public Resultado getResultadoDFS() { return resultadoDFS; }
    public Resultado getResultadoBFS() { return resultadoBFS; }
    public Resultado getResultadoDijkstra() { return resultadoDijkstra; }
    public Resultado getUltimoResultado() { return ultimoResultado; }

    private void reiniciarEstado() {
        for (Vertice v : vertices.valores()) {
            v.reiniciar();
        }
    }

    private Resultado crearResultado(String nombre, List<Vertice> orden) {
        boolean solucion = salida.isVisitado();
        LinkedList<Vertice> camino = new LinkedList<>();
        if (solucion) {
            for (Vertice v = salida; v != null; v = v.getPredecesor()) {
                camino.addFirst(v);
            }
        }
        return new Resultado(nombre, orden, camino, solucion);
    }

    public List<Vertice> DFS() {
        reiniciarEstado();
        List<Vertice> orden = new ArrayList<>();
        Deque<Vertice[]> pila = new ArrayDeque<>();
        pila.push(new Vertice[] {entrada, null});
        while (!pila.isEmpty()) {
            Vertice[] par = pila.pop();
            Vertice actual = par[0];
            if (actual.isVisitado()) continue;
            actual.setVisitado(true);
            actual.setPredecesor(par[1]);
            orden.add(actual);
            if (actual == salida) break;
            List<Arcos> ady = adyacencia.get(actual.getId());
            for (int i = ady.size() - 1; i >= 0; i--) {
                Vertice vecino = ady.get(i).otroExtremo(actual);
                if (!vecino.isVisitado()) {
                    pila.push(new Vertice[] {vecino, actual});
                }
            }
        }
        resultadoDFS = crearResultado("DFS", orden);
        ultimoResultado = resultadoDFS;
        return orden;
    }

    public List<Vertice> BFS() {
        reiniciarEstado();
        List<Vertice> orden = new ArrayList<>();
        Queue<Vertice> cola = new ArrayDeque<>();
        entrada.setDescubierto(true);
        cola.add(entrada);
        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            actual.setVisitado(true);
            orden.add(actual);
            if (actual == salida) break;
            for (Arcos arco : adyacencia.get(actual.getId())) {
                Vertice vecino = arco.otroExtremo(actual);
                if (!vecino.isDescubierto()) {
                    vecino.setDescubierto(true);
                    vecino.setPredecesor(actual);
                    cola.add(vecino);
                }
            }
        }
        resultadoBFS = crearResultado("BFS", orden);
        ultimoResultado = resultadoBFS;
        return orden;
    }

    public List<Vertice> caminoMasCorto() {
        reiniciarEstado();
        List<Vertice> orden = new ArrayList<>();
        PriorityQueue<int[]> cola = new PriorityQueue<>((x, y) -> {
            int c = Integer.compare(x[0], y[0]);
            return c != 0 ? c : Integer.compare(x[1], y[1]);
        });
        entrada.setDistancia(0);
        cola.add(new int[] {0, entrada.getId()});
        while (!cola.isEmpty()) {
            int[] par = cola.poll();
            Vertice actual = vertices.obtener(par[1]);
            if (actual.isVisitado() || par[0] > actual.getDistancia()) continue;
            actual.setVisitado(true);
            orden.add(actual);
            if (actual == salida) break;
            for (Arcos arco : adyacencia.get(actual.getId())) {
                Vertice vecino = arco.otroExtremo(actual);
                if (vecino.isVisitado()) continue;
                int nueva = actual.getDistancia() + arco.getCosto();
                if (nueva < vecino.getDistancia()) {
                    vecino.setDistancia(nueva);
                    vecino.setPredecesor(actual);
                    cola.add(new int[] {nueva, vecino.getId()});
                }
            }
        }
        resultadoDijkstra = crearResultado("Dijkstra", orden);
        ultimoResultado = resultadoDijkstra;
        return orden;
    }
}