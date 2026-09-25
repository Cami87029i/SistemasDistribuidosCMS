/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author PC
 */
public class MigracionTCP {
    ServerSocket servidor= new ServerSocket(5000);
    while(true){
    Socket cliente =servidor.accept();
    BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
    PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);
    String linea;
    
    if (pasaporte == int){
           while((linea=in.readLine()) != null){
            System.out.println("VALIDO: " +pais);
            if(pais == "BOLIVIA"){
                 pagonacional = 180*0.5;
            System.out.println("Su descuento por ser persona nacional es de: " + pagonacional);    
            }
    }else{
         while((linea=in.readLine()) != null){
            System.out.println("INVALIDO");
        }
    }
 
    }
}
