//Hecho por Angel Daniel Valdez Robles y Jim Dylan Peraza Gamez
package laberinto;

public class Vertice {
    private final int id;
    private final int fila;
    private final int columna;
    private boolean descubierto;
    private boolean visitado;
    private Vertice predecesor;
    private int distancia;

    public Vertice(int id, int fila, int columna) {
        this.id = id;
        this.fila = fila;
        this.columna = columna;
        reiniciar();
    }

    public int getId() { return id; }
    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public boolean isDescubierto() { return descubierto; }
    public void setDescubierto(boolean descubierto) { this.descubierto = descubierto; }
    public boolean isVisitado() { return visitado; }
    public void setVisitado(boolean visitado) { this.visitado = visitado; }
    public Vertice getPredecesor() { return predecesor; }
    public void setPredecesor(Vertice predecesor) { this.predecesor = predecesor; }
    public int getDistancia() { return distancia; }
    public void setDistancia(int distancia) { this.distancia = distancia; }

    public final void reiniciar() {
        descubierto = false;
        visitado = false;
        predecesor = null;
        distancia = Integer.MAX_VALUE;
    }

    @Override
    public String toString() {
        return "V" + id + "(" + fila + "," + columna + ")";
    }
}