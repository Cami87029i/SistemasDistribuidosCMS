/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.estado_receta;
import java.io.*;
import java.net.*;

/**
 *
 * @author usuario
 */
public class Servidor {
    public static void main(String[] args) {
        int puerto = 5000;

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor esperando en el puerto " + puerto);

            while (true) {
         
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado");

                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(cliente.getInputStream()));
                PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);

                String mensaje = entrada.readLine();
                System.out.println("Recibido: " + mensaje);

                salida.println("Servidor recibió: " + mensaje);

                cliente.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
