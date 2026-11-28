package laberinto;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/** Main PROVISIONAL de la fase 2: muestra los renglones leídos sin alterarlos. */
public class Main {
    public static void main(String[] args) {
        Scanner t = new Scanner(System.in);
        while (true) {
            System.out.print("Ruta del archivo (ENTER vacío para salir): ");
            if (!t.hasNextLine()) return;
            String ruta = t.nextLine().trim();
            if (ruta.isEmpty()) return;
            try {
                List<String> r = LectorLaberinto.leerRenglones(Paths.get(ruta));
                System.out.println("Renglones leídos: " + r.size());
                for (String linea : r) System.out.println("[" + linea + "] longitud=" + linea.length());
            } catch (IOException e) {
                System.out.println("No se pudo leer el archivo: " + e.getMessage());
            }
        }
    }
}
