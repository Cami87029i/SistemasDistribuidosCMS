/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 * @author PC
 */
public class ClienteTurista {
    
    
    Socket client =new Socket(127.0.0.1, 5050);
      PrintWriter out = new PrintWriter(client.getOutputStream(), true);
      BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
      System.out.println("Introduzca su numero de pasaporte");
      String respuesta =in.readLine();
      client.close();
      BancoRMI banco = 
}
