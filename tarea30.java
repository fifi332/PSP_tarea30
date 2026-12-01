
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;
import java.util.Scanner;

public class tarea30 {

    static void main() {
        servidor();
    }

    private static final String HOST = "localhost";
    private static final int PUERTO = 6666;

    private static int recordIntentos = Integer.MAX_VALUE;
    private static String recordNombre = null;

    private static final Scanner teclado = new Scanner(System.in);


    public static void servidor() {

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("Servidor esperando clientes...");

            while (true) {
                Socket cliente = servidor.accept();

                Thread hilo = new Thread(() -> atender(cliente));
                hilo.start();
            }
        } catch (IOException e) {
            System.out.println("Error en el servidor.");
        }
    }

    public static void atender(Socket cliente) {

        Random random = new Random();
        int numeroSecreto = random.nextInt(100) + 1;
        int intentos = 0;
        String nombre = null;

        try (Socket socket = cliente;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Cliente conectado.");

            String linea;

            while ((linea = in.readLine()) != null) {

                linea = linea.trim();

                if (nombre == null) {

                    if (linea.regionMatches(true, 0, "HOLA ", 0, 5)) {

                        nombre = linea.substring(5).trim();

                        if (nombre.isEmpty()) {
                            nombre = null;
                            out.println("ERR Identifícate con HOLA");
                        } else {
                            out.println("OK Hola, " + nombre);
                            System.out.println("Jugador conectado: " + nombre);
                        }

                    } else {
                        out.println("ERR Identifícate con HOLA");
                    }

                } else {
                    if (linea.equalsIgnoreCase("ADIOS")) {
                        out.println("OK Hasta luego");
                        break;
                    }

                    else if (linea.equalsIgnoreCase("RECORD")) {

                        synchronized (tarea30.class) {

                            if (recordNombre == null) {
                                out.println("OK Todavía no hay récord");
                            } else {
                                out.println("OK Récord: " + recordIntentos
                                        + " intentos (" + recordNombre + ")");
                            }
                        }
                    }

                    else {
                        try {
                            int numero = Integer.parseInt(linea);

                            if (numero < 1 || numero > 100) {
                                out.println("ERR Comando no válido");
                            } else {

                                intentos++;

                                if (numero < numeroSecreto) {
                                    out.println("MAYOR");

                                } else if (numero > numeroSecreto) {
                                    out.println("MENOR");

                                } else {

                                    out.println("ACIERTO en " + intentos + " intentos");

                                    synchronized (tarea30.class) {

                                        if (intentos < recordIntentos) {
                                            recordIntentos = intentos;
                                            recordNombre = nombre;
                                        }
                                    }
                                    break;
                                }
                            }
                        } catch (NumberFormatException e) {
                            out.println("ERR Comando no válido");
                        }
                    }
                }
            }

            System.out.println("Jugador desconectado: " +
                    (nombre == null ? "Sin identificar" : nombre));

        } catch (IOException e) {
            System.out.println("El cliente se ha desconectado.");
        }
    }


}
