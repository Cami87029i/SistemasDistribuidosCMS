/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clientetcp;

/**
 *
 * @author usuario
 */
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class ServerTCP {

    private static final int PUERTO = 5000;
    private static final String URL_DB = "jdbc:mysql://localhost:3306/bd_multas";
    private static final String USER_DB = "root";
    private static final String PASS_DB = "";

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("Servidor TCP de Multas escuchando en el puerto " + PUERTO + "...");

            while (true) {
                Socket cliente = serverSocket.accept();
                new Thread(() -> atenderCliente(cliente)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void atenderCliente(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String mensaje = in.readLine();
            System.out.println("Mensaje recibido: " + mensaje);

            if (mensaje != null && mensaje.startsWith("PAGAR:")) {
                String codigoBoleta = mensaje.split(":")[1].trim();
                boolean actualizado = registrarPagoDB(codigoBoleta);

                if (actualizado) {
                    out.println("OK: Boleta " + codigoBoleta + " actualizada a pagada.");
                } else {
                    out.println("ERROR: No se pudo pagar (no existe o ya estaba pagada).");
                }
            } else {
                out.println("ERROR: Formato inválido. Use PAGAR:<CODIGO>");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean registrarPagoDB(String codigo) {
        String sql = "UPDATE multas SET estado = 'pagada' WHERE codigo = ? AND estado = 'pendiente'";
        try (
            Connection conn = DriverManager.getConnection(URL_DB, USER_DB, PASS_DB);
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (Exception e) {
            System.err.println("Error BD: " + e.getMessage());
            return false;
        }
    }
}
