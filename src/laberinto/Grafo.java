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

/**
 * Grafo no dirigido del laberinto. Cada posición transitable es un vértice y se
 * conecta con sus vecinos ortogonales (sin diagonales ni paredes) con costo 1.
 *
 * Adyacencia: listas ligadas de adyacencia (LinkedList de Arcos por vértice).
 * Las listas se llenan en el orden arriba, derecha, abajo, izquierda, y ese orden
 * es el que respetan DFS y BFS.
 */
public class Grafo {
    /** Desplazamientos en orden: arriba, derecha, abajo, izquierda. */
    private static final int[] DF = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};

    private final Laberinto laberinto;
    private final Vertices vertices = new Vertices();
    private final Hashtable<Integer, LinkedList<Arcos>> adyacencia = new Hashtable<>();
    private final Vertice entrada;
    private final Vertice salida;
    private int numeroArcos;

    // Resultados de la última ejecución de cada algoritmo (null si aún no se ejecuta).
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

    /** Identificador único: fila * columnas + columna. */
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
        // 2) Arcos entre vecinos ortogonales transitables, en orden U, R, D, L.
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
        numeroArcos = extremos / 2;   // cada arista se guarda en las listas de sus dos extremos
    }

    public Laberinto getLaberinto() { return laberinto; }
    public Vertices getVertices() { return vertices; }
    public Vertice getEntrada() { return entrada; }
    public Vertice getSalida() { return salida; }
    public int getNumeroVertices() { return vertices.tamano(); }
    public int getNumeroArcos() { return numeroArcos; }

    /** Arcos del vértice, en orden arriba, derecha, abajo, izquierda. */
    public List<Arcos> getAdyacentes(Vertice vertice) {
        return Collections.unmodifiableList(adyacencia.get(vertice.getId()));
    }

    public Resultado getResultadoDFS() { return resultadoDFS; }
    public Resultado getResultadoBFS() { return resultadoBFS; }
    public Resultado getResultadoDijkstra() { return resultadoDijkstra; }
    /** Resultado del algoritmo que se ejecutó más recientemente. */
    public Resultado getUltimoResultado() { return ultimoResultado; }

    /** Reinicia el estado de todos los vértices para no depender de ejecuciones anteriores. */
    private void reiniciarEstado() {
        for (Vertice v : vertices.valores()) {
            v.reiniciar();
        }
    }

    /**
     * Reconstruye el camino con los predecesores (si la salida fue procesada)
     * y guarda el resultado en un objeto Resultado.
     */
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

    /**
     * Recorrido en profundidad con pila. Visitar = entrar al vértice (sacarlo de la pila
     * por primera vez). Los vecinos se apilan en orden inverso (izquierda, abajo, derecha,
     * arriba) para que el primero en procesarse sea arriba, luego derecha, abajo e izquierda.
     * Equivale al DFS recursivo. El camino obtenido no necesariamente es mínimo.
     */
    public List<Vertice> DFS() {
        reiniciarEstado();
        List<Vertice> orden = new ArrayList<>();
        Deque<Vertice[]> pila = new ArrayDeque<>();   // pares {vértice, predecesor}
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

    /**
     * Recorrido en anchura con cola. Visitar = retirar el vértice de la cola. Cada vértice
     * se marca como descubierto al encolarlo (y ahí se registra su predecesor), por lo que
     * nunca se encola dos veces. Con costo 1 por movimiento, el camino obtenido es mínimo.
     */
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

    /**
     * Dijkstra (independiente de BFS). Mantiene distancias desde la entrada y actualiza el
     * predecesor solo cuando encuentra una distancia estrictamente menor. Visitar = fijar
     * definitivamente el vértice de menor distancia.
     *
     * Desempate reproducible: la cola de prioridad ordena por (distancia, identificador),
     * es decir, entre distancias iguales se procesa el vértice con menor identificador.
     * No depende del orden de la Hashtable. Se usan entradas con eliminación perezosa:
     * las entradas desactualizadas se descartan al sacarlas.
     */
    public List<Vertice> caminoMasCorto() {
        reiniciarEstado();
        List<Vertice> orden = new ArrayList<>();
        PriorityQueue<int[]> cola = new PriorityQueue<>((x, y) -> {
            int c = Integer.compare(x[0], y[0]);          // distancia
            return c != 0 ? c : Integer.compare(x[1], y[1]); // identificador
        });
        entrada.setDistancia(0);
        cola.add(new int[] {0, entrada.getId()});
        while (!cola.isEmpty()) {
            int[] par = cola.poll();
            Vertice actual = vertices.obtener(par[1]);
            if (actual.isVisitado() || par[0] > actual.getDistancia()) continue;  // entrada obsoleta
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
