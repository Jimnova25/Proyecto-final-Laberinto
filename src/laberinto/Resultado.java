package laberinto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Resultado de ejecutar un algoritmo: orden de visita, camino final e indicador de solución. */
public class Resultado {
    private final String nombre;
    private final List<Vertice> ordenVisita;
    private final List<Vertice> camino;
    private final boolean haySolucion;

    public Resultado(String nombre, List<Vertice> ordenVisita, List<Vertice> camino, boolean haySolucion) {
        this.nombre = nombre;
        this.ordenVisita = Collections.unmodifiableList(new ArrayList<>(ordenVisita));
        this.camino = Collections.unmodifiableList(new ArrayList<>(camino));
        this.haySolucion = haySolucion;
    }

    public String getNombre() { return nombre; }
    public List<Vertice> getOrdenVisita() { return ordenVisita; }
    public List<Vertice> getCamino() { return camino; }
    public boolean haySolucion() { return haySolucion; }
    public int numeroVisitados() { return ordenVisita.size(); }

    /** Longitud en movimientos (vértices del camino - 1), o -1 si no existe camino. */
    public int longitudMovimientos() {
        return haySolucion ? camino.size() - 1 : -1;
    }
}
