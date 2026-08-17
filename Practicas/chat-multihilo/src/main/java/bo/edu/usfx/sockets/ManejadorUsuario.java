package bo.edu.usfx.sockets;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ManejadorUsuario implements Runnable {
    // Mapas globales compartidos thread-safe
    public static final Map<String, Sala> SALAS = new ConcurrentHashMap<>();
    public static final Map<String, ManejadorUsuario> USUARIOS = new ConcurrentHashMap<>();
    public static final AtomicInteger CONTADOR_HISTORICO = new AtomicInteger(0);

    private final Socket socket;
    private final int idConexion;
    private PrintWriter out;
    private String nick;
    private Sala salaActual;
    private volatile boolean conectado = true;

    public ManejadorUsuario(Socket socket, int idConexion) {
        this.socket = socket;
        this.idConexion = idConexion;
        this.nick = "user" + idConexion;
    }

    public String getNick() {
        return nick;
    }

    // Sincronizado para evitar colisiones si dos hilos intentan escribir al mismo socket al mismo tiempo
    public synchronized void enviarMensaje(String mensaje) {
        if (out != null) {
            out.println(mensaje);
        }
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter escritor = new PrintWriter(socket.getOutputStream(), true)) {

            this.out = escritor;
            USUARIOS.put(this.nick.toLowerCase(), this);

            // Sala por defecto
            Sala general = SALAS.computeIfAbsent("general", Sala::new);
            this.salaActual = general;
            general.agregarMiembro(this);

            enviarMensaje("=== Bienvenido al Chat USFX ===");
            enviarMensaje("Tu apodo inicial es: " + this.nick);
            enviarMensaje("Te encuentras en la sala: " + this.salaActual.getNombre());
            enviarMensaje("Comandos disponibles: /nick, /salas, /crear, /unirse, /quien, /privado, /estado, /historial, /salir\n");
            
            salaActual.difundir(">>> " + this.nick + " ha entrado a la sala.", this);

            String linea;
            while (conectado && (linea = in.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;

                if (linea.startsWith("/")) {
                    procesarComando(linea);
                } else {
                    salaActual.difundir("[" + this.nick + "]: " + linea, this);
                }
            }

        } catch (IOException e) {
            System.err.println("Desconexión abrupta del cliente " + nick + ": " + e.getMessage());
        } finally {
            desconectar();
        }
    }

    private void procesarComando(String linea) {
        String[] partes = linea.split(" ", 3);
        String comando = partes[0].toLowerCase();

        switch (comando) {
            case "/nick":
                if (partes.length < 2) {
                    enviarMensaje("[Servidor] Uso: /nick <nuevo_apodo>");
                    return;
                }
                cambiarNick(partes[1].trim());
                break;

            case "/salas":
                enviarMensaje("=== Salas disponibles ===");
                for (Sala s : SALAS.values()) {
                    enviarMensaje("• " + s.getNombre() + " (" + s.getCantidadMiembros() + " usuarios)");
                }
                break;

            case "/crear":
                if (partes.length < 2) {
                    enviarMensaje("[Servidor] Uso: /crear <nombre_sala>");
                    return;
                }
                crearSala(partes[1].trim().toLowerCase());
                break;

            case "/unirse":
                if (partes.length < 2) {
                    enviarMensaje("[Servidor] Uso: /unirse <nombre_sala>");
                    return;
                }
                unirseASala(partes[1].trim().toLowerCase());
                break;

            case "/quien":
                enviarMensaje("=== Usuarios en la sala '" + salaActual.getNombre() + "' ===");
                for (ManejadorUsuario u : salaActual.getMiembros()) {
                    enviarMensaje("- " + u.getNick());
                }
                break;

            case "/privado":
                if (partes.length < 3) {
                    enviarMensaje("[Servidor] Uso: /privado <apodo> <mensaje>");
                    return;
                }
                enviarPrivado(partes[1].trim().toLowerCase(), partes[2]);
                break;

            case "/estado":
                enviarMensaje("=== Estado del Servidor ===");
                enviarMensaje("Usuarios conectados actualmente: " + USUARIOS.size());
                enviarMensaje("Total histórico de conexiones: " + CONTADOR_HISTORICO.get());
                enviarMensaje("Cantidad de salas: " + SALAS.size());
                break;

            case "/historial":
                List<String> hist = salaActual.getHistorial();
                enviarMensaje("=== Últimos mensajes en '" + salaActual.getNombre() + "' ===");
                if (hist.isEmpty()) {
                    enviarMensaje("(No hay mensajes previos en esta sala)");
                } else {
                    for (String msg : hist) {
                        enviarMensaje(msg);
                    }
                }
                break;

            case "/salir":
                enviarMensaje("[Servidor] Desconectando...");
                conectado = false;
                break;

            default:
                enviarMensaje("[Servidor] Comando no reconocido. Usa /salas, /crear, /unirse, /nick, /privado, /quien, /estado, /historial o /salir");
                break;
        }
    }

    private void cambiarNick(String nuevoNick) {
        String claveNueva = nuevoNick.toLowerCase();
        if (USUARIOS.containsKey(claveNueva)) {
            enviarMensaje("[Servidor] Error: El apodo '" + nuevoNick + "' ya está en uso.");
            return;
        }
        USUARIOS.remove(this.nick.toLowerCase());
        String viejoNick = this.nick;
        this.nick = nuevoNick;
        USUARIOS.put(claveNueva, this);
        enviarMensaje("[Servidor] Tu apodo ha sido cambiado a: " + this.nick);
        salaActual.difundir(">>> " + viejoNick + " ahora se llama " + this.nick, this);
    }

    private void crearSala(String nombreSala) {
        if (SALAS.containsKey(nombreSala)) {
            enviarMensaje("[Servidor] Error: La sala '" + nombreSala + "' ya existe.");
            return;
        }
        Sala nuevaSala = new Sala(nombreSala);
        SALAS.put(nombreSala, nuevaSala);
        enviarMensaje("[Servidor] Sala '" + nombreSala + "' creada con éxito.");
        cambiarDeSala(nuevaSala);
    }

    private void unirseASala(String nombreSala) {
        Sala destino = SALAS.get(nombreSala);
        if (destino == null) {
            enviarMensaje("[Servidor] Error: La sala '" + nombreSala + "' no existe. Crea una con /crear " + nombreSala);
            return;
        }
        if (destino == salaActual) {
            enviarMensaje("[Servidor] Ya te encuentras en la sala '" + nombreSala + "'.");
            return;
        }
        cambiarDeSala(destino);
    }

    private void cambiarDeSala(Sala destino) {
        salaActual.removerMiembro(this);
        salaActual.difundir("<<< " + this.nick + " ha salido hacia la sala '" + destino.getNombre() + "'.", this);

        this.salaActual = destino;
        destino.agregarMiembro(this);
        enviarMensaje("[Servidor] Te has unido a la sala: " + destino.getNombre());
        destino.difundir(">>> " + this.nick + " ha entrado a la sala.", this);
    }

    private void enviarPrivado(String destinoNick, String mensaje) {
        ManejadorUsuario receptor = USUARIOS.get(destinoNick);
        if (receptor == null) {
            enviarMensaje("[Servidor] Error: El usuario '" + destinoNick + "' no está conectado.");
            return;
        }
        receptor.enviarMensaje("[Mensaje Privado de " + this.nick + "]: " + mensaje);
        enviarMensaje("[Mensaje Privado a " + receptor.getNick() + "]: " + mensaje);
    }

    private void desconectar() {
        conectado = false;
        USUARIOS.remove(this.nick.toLowerCase());
        if (salaActual != null) {
            salaActual.removerMiembro(this);
            salaActual.difundir("<<< " + this.nick + " se ha desconectado.", this);
        }
        try {
            socket.close();
        } catch (IOException ignored) {}
        System.out.println("Cliente " + nick + " desconectado.");
    }
}