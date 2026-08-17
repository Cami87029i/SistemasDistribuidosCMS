package bo.edu.usfx.sockets;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorSalas {
    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        int maxHilos = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        ServerSocket servidor = new ServerSocket(puerto);
        ExecutorService pool = Executors.newFixedThreadPool(maxHilos);

        // Inicializar sala general por defecto
        ManejadorUsuario.SALAS.put("general", new Sala("general"));

        System.out.println("==========================================");
        System.out.println(" Servidor de Chat con Salas Temáticas USFX ");
        System.out.println(" Puerto: " + puerto + " | Pool: " + maxHilos + " hilos");
        System.out.println("==========================================");

        while (true) {
            Socket cliente = servidor.accept();
            int id = ManejadorUsuario.CONTADOR_HISTORICO.incrementAndGet();
            System.out.println("Conexión #" + id + " aceptada desde: " + cliente.getInetAddress().getHostAddress());
            pool.execute(new ManejadorUsuario(cliente, id));
        }
    }
}