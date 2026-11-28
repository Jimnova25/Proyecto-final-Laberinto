package laberinto;

import java.util.Scanner;

/**
 * Main PROVISIONAL de la fase 7: permite probar lo implementado hasta este issue.
 * El menú completo llega en el Issue 10.
 */
public class Main {
    private static void resumen(Resultado r) {
        System.out.println("  " + r.getNombre() + ": visitados=" + r.numeroVisitados()
                + (r.haySolucion() ? ", movimientos=" + r.longitudMovimientos() : ", sin solución"));
    }

    public static void main(String[] args) {
        Scanner t = new Scanner(System.in);
        while (true) {
            System.out.print("Ruta del archivo (ENTER vacío para salir): ");
            if (!t.hasNextLine()) return;
            String ruta = t.nextLine().trim();
            if (ruta.isEmpty()) return;
            try {
                Laberinto lab = LectorLaberinto.cargar(ruta);
                System.out.println("Laberinto válido: " + lab.getFilas() + " renglones x " + lab.getColumnas() + " columnas");
                System.out.println("  Entrada: (" + lab.getFilaEntrada() + ", " + lab.getColumnaEntrada()
                        + ")   Salida: (" + lab.getFilaSalida() + ", " + lab.getColumnaSalida() + ")");
                Grafo g = new Grafo(lab);
                System.out.println("  Vértices: " + g.getNumeroVertices() + "   Arcos: " + g.getNumeroArcos());
                g.DFS(); resumen(g.getResultadoDFS());
                g.BFS(); resumen(g.getResultadoBFS());
                g.caminoMasCorto(); resumen(g.getResultadoDijkstra());
            } catch (ArchivoInvalidoException e) {
                System.out.println("No se pudo cargar el laberinto: " + e.getMessage());
            }
        }
    }
}
