package bo.edu.usfx.sockets;

import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class Manejador implements Runnable {
    // Lista compartida thread-safe para que todos los hilos conozcan a los clientes conectados
    private static final Set<Manejador> CLIENTES = new CopyOnWriteArraySet<>();

    private final Socket cliente;
    private final int id;
    private PrintWriter salida;

    public Manejador(Socket cliente, int id) {
        this.cliente = cliente;
        this.id = id;
    }

    @Override
    public void run() {
        String hilo = Thread.currentThread().getName();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)) {

            this.salida = out;
            CLIENTES.add(this);

            out.println("Bienvenido. Le atiende el hilo: " + hilo);
            difundir(">>> Cliente " + id + " ha entrado al chat.");

            String linea;
            while ((linea = in.readLine()) != null) {
                System.out.println("[" + hilo + "] cliente " + id + ": " + linea);
                difundir("cliente-" + id + "> " + linea);
            }

        } catch (IOException e) {
            System.err.println("Error/desconexión con el cliente " + id + ": " + e.getMessage());
        } finally {
            CLIENTES.remove(this);
            difundir("<<< Cliente " + id + " ha salido del chat.");
            try {
                cliente.close();
            } catch (IOException ignored) {}
            System.out.println("Cliente " + id + " desconectado.");
        }
    }

    private void difundir(String mensaje) {
        for (Manejador m : CLIENTES) {
            if (m != this && m.salida != null) {
                m.salida.println(mensaje);
            }
        }
    }
}