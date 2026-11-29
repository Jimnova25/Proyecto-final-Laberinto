package laberinto;

import java.util.Scanner;

/**
 * Main PROVISIONAL de la fase 9: permite probar lo implementado hasta este issue.
 * El menú completo llega en el Issue 10.
 */
public class Main {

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
                Visualizador v = new Visualizador(g, t);
                while (true) {
                    System.out.print("Algoritmo (2=DFS 3=BFS 4=Dijkstra 5=las tres 0=otro laberinto): ");
                    if (!t.hasNextLine()) return;
                    String op = t.nextLine().trim();
                    if (op.equals("0")) break;
                    switch (op) {
                    case "2": v.despliegaLaberinto(g.DFS()); break;
                    case "3": v.despliegaLaberinto(g.BFS()); break;
                    case "4": v.despliegaLaberinto(g.caminoMasCorto()); break;
                    case "5": v.mostrarTresSoluciones(); break;
                    default: System.out.println("Opción no válida.");
                    }
                }
            } catch (ArchivoInvalidoException e) {
                System.out.println("No se pudo cargar el laberinto: " + e.getMessage());
            }
        }
    }
}
