package bo.edu.usfx.sockets;

import java.io.*;
import java.net.*;

public class ClienteChat {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = 5000;

        Socket socket = new Socket(host, puerto);
        System.out.println("Conectado al servidor " + host + ":" + puerto);

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

        // Hilo demonio receptor para no bloquear la lectura del teclado
        Thread receptor = new Thread(() -> {
            try {
                String mensaje;
                while ((mensaje = in.readLine()) != null) {
                    System.out.println(" " + mensaje);
                }
            } catch (IOException e) {
                System.out.println("Conexión terminada");
            }
        }, "hilo-receptor");

        receptor.setDaemon(true);
        receptor.start();

        String texto;
        while ((texto = teclado.readLine()) != null) {
            out.println(texto);
        }

        socket.close();
    }
}