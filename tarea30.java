
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.ConnectException;
import java.util.Random;
import java.util.Scanner;

public class tarea30 {

    private static final String HOST = "localhost";
    private static final int PUERTO = 6666;

    // Récord compartido entre todos los jugadores
    private static int recordIntentos = Integer.MAX_VALUE;
    private static String recordNombre = null;

    // Scanner compartido
    private static Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("1. Servidor");
        System.out.println("2. Cliente");
        System.out.print("Elige: ");
        String opcion = teclado.nextLine();

        if (opcion.equals("1")) {
            servidor();
        } else if (opcion.equals("2")) {
            cliente();
        }
    }

    // SERVIDOR
    public static void servidor() {

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("Servidor esperando clientes...");

            while (true) {

                Socket cliente = servidor.accept();

                // Creamos un hilo para cada jugador
                Thread hilo = new Thread(() -> atender(cliente));

                hilo.start();
            }

        } catch (IOException e) {
            System.out.println("Error en el servidor.");
        }
    }

    // ATENDER A CADA JUGADOR
    public static void atender(Socket cliente) {

        // Cada jugador tiene su propio número e intentos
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

                // El jugador debe identificarse primero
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

                    // Salir de la partida
                    if (linea.equalsIgnoreCase("ADIOS")) {
                        out.println("OK Hasta luego");
                        break;
                    }

                    // Consultar el récord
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

                    // Comprobar el número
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

                                    // Actualizar el récord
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

    // CLIENTE
    public static void cliente() {

        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.print("Introduce tu nombre: ");
            String nombre = teclado.nextLine();

            // Identificarse
            out.println("HOLA " + nombre);

            String respuesta = in.readLine();

            if (respuesta == null) {
                System.out.println("El servidor ha cerrado la conexión.");
                return;
            }

            System.out.println(respuesta);

            if (!respuesta.startsWith("OK")) {
                return;
            }

            System.out.println("Adivina el número del 1 al 100.");
            System.out.println("También puedes escribir RECORD o ADIOS.");

            while (true) {

                System.out.print("Escribe: ");
                String linea = teclado.nextLine();

                // Enviar mensaje al servidor
                out.println(linea);

                // Recibir respuesta
                respuesta = in.readLine();

                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                System.out.println(respuesta);

                if (respuesta.startsWith("ACIERTO") ||
                        respuesta.startsWith("OK Hasta luego")) {
                    break;
                }
            }

        } catch (ConnectException e) {
            System.out.println("No hay ningún servidor escuchando.");
        } catch (IOException e) {
            System.out.println("Se ha perdido la conexión.");
        }
    }
}
