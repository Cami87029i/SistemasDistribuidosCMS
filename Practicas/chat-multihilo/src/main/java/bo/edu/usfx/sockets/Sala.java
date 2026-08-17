package bo.edu.usfx.sockets;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class Sala {
    private final String nombre;
    // Set thread-safe para iterar y modificar miembros sin ConcurrentModificationException
    private final Set<ManejadorUsuario> miembros = new CopyOnWriteArraySet<>();
    // Lista sincronizada para almacenar los últimos 10 mensajes (Bonus /historial)
    private final List<String> historial = Collections.synchronizedList(new LinkedList<>());

    public Sala(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidadMiembros() {
        return miembros.size();
    }

    public Set<ManejadorUsuario> getMiembros() {
        return miembros;
    }

    public void agregarMiembro(ManejadorUsuario usuario) {
        miembros.add(usuario);
    }

    public void removerMiembro(ManejadorUsuario usuario) {
        miembros.remove(usuario);
    }

    // Difunde un mensaje a todos los miembros de esta sala
    public void difundir(String mensaje, ManejadorUsuario remitente) {
        agregarAlHistorial(mensaje);
        for (ManejadorUsuario m : miembros) {
            if (remitente == null || m != remitente) {
                m.enviarMensaje(mensaje);
            }
        }
    }

    private void agregarAlHistorial(String mensaje) {
        synchronized (historial) {
            if (historial.size() >= 10) {
                historial.remove(0);
            }
            historial.add(mensaje);
        }
    }

    public List<String> getHistorial() {
        synchronized (historial) {
            return new LinkedList<>(historial);
        }
    }
}