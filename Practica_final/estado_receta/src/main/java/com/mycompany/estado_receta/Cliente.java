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
public class Cliente {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 5000)) {

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            // Mandar un mensaje
            salida.println("VENDER|REC-12345678");

            // Leer la respuesta
            String respuesta = entrada.readLine();
            System.out.println("Respuesta: " + respuesta);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}