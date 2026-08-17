/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interaccion;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClienteOperacion {

    public static void main(String[] args) {
        int port = 5002;
        Scanner sc = new Scanner(System.in);

        System.out.print("Introduzca la IP del servidor (o localhost): ");
        String ip = sc.nextLine();

        try {
            Socket client = new Socket(ip, port);
            PrintStream toServer = new PrintStream(client.getOutputStream());
            BufferedReader fromServer = new BufferedReader(new InputStreamReader(client.getInputStream()));

            // 1. Enviar primer número
            System.out.print("Introduzca el primer numero: ");
            String num1 = sc.nextLine();
            toServer.println(num1);

            // 2. Leer mensaje del servidor y enviar segundo número
            String msg1 = fromServer.readLine();
            System.out.println(msg1);
            String num2 = sc.nextLine();
            toServer.println(num2);

            // 3. Leer menú del servidor y enviar la opción
            String msg2 = fromServer.readLine();
            System.out.println(msg2);
            String op = sc.nextLine();
            toServer.println(op);

            // 4. Leer respuesta final
            String respuesta = fromServer.readLine();
            System.out.println("Resultado: " + respuesta);

            client.close();
            sc.close();
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}