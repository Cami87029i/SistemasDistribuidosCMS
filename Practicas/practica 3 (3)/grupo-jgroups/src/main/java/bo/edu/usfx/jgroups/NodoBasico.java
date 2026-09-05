package bo.edu.usfx.jgroups;

import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.ObjectMessage;
import org.jgroups.Receiver;
import org.jgroups.View;

public class NodoBasico {
    public static void main(String[] args) throws Exception {
        String nombre = args.length > 0 ? args[0] : "nodo-" + (int) (Math.random() * 100);
        JChannel canal = new JChannel(); // usa udp.xml por defecto
        canal.name(nombre); // nombre lógico del miembro
        
        canal.setReceiver(new Receiver() {
            @Override
            public void viewAccepted(View vista) {
                System.out.println("** Nueva vista: " + vista);
            }

            @Override
            public void receive(Message msg) {
                System.out.println("[" + msg.getSrc() + "] " + msg.getObject());
            }
        });

        canal.connect("ClusterSIS258"); // se une al grupo (o lo crea)
        System.out.println("Conectado como " + canal.getAddress() + " | coordinador: " + canal.getView().getCoord());

        for (int i = 1; i <= 5; i++) {
            // destino null = TODOS los miembros del grupo
            canal.send(new ObjectMessage(null, "Hola #" + i + " desde " + nombre));
            Thread.sleep(3000);
        }

        canal.close(); // sale del grupo ordenadamente
    }
}