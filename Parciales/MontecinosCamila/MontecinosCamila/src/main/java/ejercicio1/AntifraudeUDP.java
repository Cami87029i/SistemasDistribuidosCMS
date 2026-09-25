/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 *
 * @author PC
 */
public class AntifraudeUDP {    
    DatagramSocket=  socketUDP = new  DatagramSocket(3307);
    byte[] buffer = new byte[1000];
    private DatagramSocket socketUDP;
    while(true){
    DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
    socketUDP.receive(peticion);
    String cadena = new String(peticion.getData(), 0, peticion.getLength());
    String respuestaStr = procesar (cadena);
    byte [] datos =respuestaStr.getBytes();
    DatagramPacket respuesta = new DatagramPacket(
    datos, datos.length, peticion.getAddress(),peticion.getPort());
    socketUDP.send(respuesta);
    }
}
