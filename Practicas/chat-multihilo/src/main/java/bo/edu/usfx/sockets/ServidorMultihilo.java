package bo.edu.usfx.sockets;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ServidorMultihilo {
    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        int hilos = args.length > 1 ? Integer.parseInt(args[1]) : 4;

        ServerSocket servidor = new ServerSocket(puerto);
        ExecutorService pool = Executors.newFixedThreadPool(hilos);

        System.out.println("Servidor multihilo en el puerto " + puerto + " con pool de " + hilos + " hilos.");
        int contador = 0;

        while (true) {
            Socket cliente = servidor.accept(); // Solo acepta conexiones
            contador++;
            System.out.println("Conexion #" + contador + " desde " + cliente.getInetAddress().getHostAddress());
            pool.execute(new Manejador(cliente, contador)); // Delega la atención al pool
        }
    }
}
