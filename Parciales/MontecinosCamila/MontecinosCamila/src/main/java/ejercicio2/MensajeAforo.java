/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio2;

import java.io.Serializable;

/**
 *
 * @author PC
 */
public class MensajeAforo implements Serializable{
    String puerta;
    int personas;

    public MensajeAforo(String puerta, int personas) {
        this.puerta = puerta;
        this.personas = personas;
    }

    public String getPuerta() {
        return puerta;
    }

    public int getPersonas() {
        return personas;
    }

    public void setPuerta(String puerta) {
        this.puerta = puerta;
    }

    public void setPersonas(int personas) {
        this.personas = personas;
    }
   JChannel canal = new JChannel();
   canal.name("Puertas");
   canal.setReceiver(new Receiver(){
       public void viewAccepted (View aforo) {
           System.out.println("Vista del aforo: " + aforo ); }
       public void receive(Message msg) {
           System.out.println(msg.getSrc() + ": " + msg.getObject());
       }
   });
   canal.connect("AforoSIS258");
    canal.send(new ObjectMessage(null, "Hola! " + nombre + "La capacidad del AFORO SIS258 es de: "+ aforoMaximo));
    canal.close();
}
