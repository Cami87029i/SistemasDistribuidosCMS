/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClienreOperacion {

    public static void main(String[] args) {
        int port = 5002;
        Scanner sc = new Scanner(System.in);

        System.out.print("Introduzca la IP del servidor: ");
        String ip = sc.nextLine();

        try {
            Socket client = new Socket(ip, port);
            PrintStream toServer = new PrintStream(client.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(client.getInputStream()));

            System.out.print("Introduzca la cadena (ej. suma:5:4): ");
            String mensaje = sc.nextLine();

            toServer.println(mensaje);

            String respuesta = fromServer.readLine();
            System.out.println("Respuesta del servidor: " + respuesta);

            client.close();
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}
