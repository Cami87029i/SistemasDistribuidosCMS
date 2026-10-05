/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author PC
 */
public class MigracionTCP {
    int port = 5000;
    ServerSocket server;
    while(true){
        try{
            server = new ServerSocket(port);
            System.out.println("Se inicio el servidor con exito");
            Socket client;
            PrintStream toClient;
            client= server.accept();
            BufferedReader fromClient = new BufferedReader(new InputStreamReader(client.getInputStream()));
            System.out.println("Cleinte conectado");
            String recibido= fromClient.readLine();
            System.out.println("Cleinte envío un mensaje: " + recibido);
            String respuesta= procesarSolicitud(recibido);
            toClient.println(respuesta);
        }catch (IOException ex){
            System.out.print(ex.getMessage());
        }
    }
public static String procesarSolicitud(String cadena){
    String [] comando=cadena.split(":");
    if("123".equals(comando[1])){
        return "valido:Bolivia";
    }else{
        return "invalido";
    }
            
}
        
}
