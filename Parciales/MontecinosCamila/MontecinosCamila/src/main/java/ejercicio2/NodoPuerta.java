/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio2;

/**
 *
 * @author PC
 */
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Scanner;

import org.jgroups.Address;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.ObjectMessage;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.util.Util;

public class NodoPuerta implements Receiver {

    private String nombrePuerta;
    private int aforoMaximo;
    private int ocupacionActual = 0;

    private JChannel canal;
    private View vistaActual;

    public NodoPuerta(String nombrePuerta, int aforoMaximo) {
        this.nombrePuerta = nombrePuerta;
        this.aforoMaximo = aforoMaximo;
    }

    public void iniciar() throws Exception {
        canal = new JChannel();
        canal.name(this.nombrePuerta);
        canal.setReceiver(this);

        canal.connect("AforoSIS258");
        canal.getState(null, 5000);

        bucleComandos();

        canal.close();
    }

    private void bucleComandos() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Puerta [" + nombrePuerta + "] en línea. Comandos: /entrar n, /salir n, /estado, /exit");

        while (true) {
            String linea = scanner.nextLine().trim();
            if (linea.equalsIgnoreCase("/exit")) {
                break;
            }

            if (linea.startsWith("/entrar")) {
                procesarEntrar(linea);
            } else if (linea.startsWith("/salir")) {
                procesarSalir(linea);
            } else if (linea.equalsIgnoreCase("/estado")) {
                mostrarEstado();
            } else {
                System.out.println("Comando no reconocido.");
            }
        }
        scanner.close();
    }

    private void procesarEntrar(String linea) {
        try {
            String[] partes = linea.split(" ");
            int n = Integer.parseInt(partes[1]);
            if (n <= 0) {
                System.out.println("La cantidad debe ser mayor a 0.");
                return;
            }

            Address coordinador = canal.getView().getMembers().get(0);
            MensajeAforo peticion = new MensajeAforo(MensajeAforo.Tipo.SOLICITUD, nombrePuerta, n);

            canal.send(new ObjectMessage(coordinador, peticion));
            System.out.println(">> Solicitud enviada al coordinador para " + n + " persona(s)...");
        } catch (Exception e) {
            System.out.println("Uso: /entrar <cantidad>");
        }
    }

    private void procesarSalir(String linea) {
        try {
            String[] partes = linea.split(" ");
            int n = Integer.parseInt(partes[1]);
            if (n <= 0) {
                System.out.println("La cantidad debe ser mayor a 0.");
                return;
            }

            MensajeAforo salida = new MensajeAforo(MensajeAforo.Tipo.SALIDA, nombrePuerta, n);
            canal.send(new ObjectMessage(null, salida));
        } catch (Exception e) {
            System.out.println("Uso: /salir <cantidad>");
        }
    }

    private void mostrarEstado() {
        synchronized (this) {
            System.out.println("Ocupación: " + ocupacionActual + " / " + aforoMaximo);
            if (ocupacionActual >= aforoMaximo) {
                System.out.println("AFORO COMPLETO");
            }
        }
    }

    @Override
    public void receive(Message msg) {
        Object obj = null;
        if (msg instanceof ObjectMessage) {
            obj = ((ObjectMessage) msg).getObject();
        } else {
            obj = msg.getObject();
        }

        if (!(obj instanceof MensajeAforo)) return;

        MensajeAforo mensaje = (MensajeAforo) obj;
        Address remitente = msg.getSrc();

        switch (mensaje.getTipo()) {
            case SOLICITUD:
                Address coordinador = canal.getView().getMembers().get(0);
                if (canal.getAddress().equals(coordinador)) {
                    synchronized (this) {
                        if (ocupacionActual + mensaje.getPersonas() <= aforoMaximo) {
                            MensajeAforo resp = new MensajeAforo(MensajeAforo.Tipo.ACEPTADO, mensaje.getPuerta(), mensaje.getPersonas());
                            try {
                                canal.send(new ObjectMessage(null, resp));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            MensajeAforo rechazo = new MensajeAforo(MensajeAforo.Tipo.RECHAZADO, mensaje.getPuerta(), mensaje.getPersonas());
                            try {
                                canal.send(new ObjectMessage(remitente, rechazo));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
                break;

            case ACEPTADO:
                synchronized (this) {
                    ocupacionActual += mensaje.getPersonas();
                    System.out.println("\n[+] Ingreso ACEPTADO (" + mensaje.getPuerta() + "): +" + mensaje.getPersonas()
                            + " | Ocupación: " + ocupacionActual + "/" + aforoMaximo);
                    if (ocupacionActual >= aforoMaximo) {
                        System.out.println("AFORO COMPLETO");
                    }
                }
                break;

            case RECHAZADO:
                System.out.println("\n[-] Ingreso RECHAZADO por el coordinador: Aforo insuficiente.");
                break;

            case SALIDA:
                synchronized (this) {
                    ocupacionActual = Math.max(0, ocupacionActual - mensaje.getPersonas());
                    System.out.println("\n[-] Salida registrada (" + mensaje.getPuerta() + "): -" + mensaje.getPersonas()
                            + " | Ocupación: " + ocupacionActual + "/" + aforoMaximo);
                }
                break;
        }
    }

    @Override
    public void viewAccepted(View nuevaVista) {
        if (vistaActual != null) {
            // Miembros que entraron: presentes en la nueva vista pero no en la anterior
            List<Address> entraron = new java.util.ArrayList<>(nuevaVista.getMembers());
            entraron.removeAll(vistaActual.getMembers());

            // Miembros que salieron: presentes en la vista anterior pero no en la nueva
            List<Address> salieron = new java.util.ArrayList<>(vistaActual.getMembers());
            salieron.removeAll(nuevaVista.getMembers());

            for (Address a : entraron) {
                System.out.println("--> Puerta ingresó: " + a);
            }
            for (Address a : salieron) {
                System.out.println("<-- Puerta salió: " + a);
            }
        }
        this.vistaActual = nuevaVista;
        System.out.println("Coordinador actual: " + nuevaVista.getMembers().get(0));
    }

    @Override
    public void getState(OutputStream output) throws Exception {
        synchronized (this) {
            Util.objectToStream(ocupacionActual, new DataOutputStream(output));
        }
    }

    @Override
    public void setState(InputStream input) throws Exception {
        synchronized (this) {
            this.ocupacionActual = (Integer) Util.objectFromStream(new DataInputStream(input));
            System.out.println("Estado recibido del coordinador. Ocupación actual: " + ocupacionActual);
        }
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java NodoPuerta <nombre> <aforoMaximo>");
            return;
        }

        String nombre = args[0];
        int aforo = Integer.parseInt(args[1]);

        try {
            new NodoPuerta(nombre, aforo).iniciar();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
