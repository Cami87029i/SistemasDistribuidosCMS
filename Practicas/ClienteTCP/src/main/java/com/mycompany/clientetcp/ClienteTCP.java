/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.clientetcp;

/**
 *
 * @author usuario
 */
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
public class ClienteTCP {

    public static void main(String[] args) {
        String codigo = "BOL-001";
        String ci = "1234567";

        String respuestaGraphQL = consultarGraphQL(codigo, ci);
        System.out.println("Respuesta GraphQL: " + respuestaGraphQL);

        if (!respuestaGraphQL.contains("\"errors\"") && respuestaGraphQL.contains(codigo)) {
            System.out.println("Boleta validada. Procesando pago por Socket TCP...");
            
            String respuestaTCP = pagarPorSocketTCP(codigo);
            System.out.println("Respuesta Servidor TCP: " + respuestaTCP);
        } else {
            System.out.println("Cobro rechazado según validación de GraphQL.");
        }
    }

    private static String consultarGraphQL(String codigo, String ci) {
        try {
            URL url = new URL("http://localhost:4000/graphql");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String query = String.format(
                "{\"query\":\"query { validarMultaPago(codigo: \\\"%s\\\", ci_conductor: \\\"%s\\\") { codigo nombre_conductor monto estado } }\"}",
                codigo, ci
            );

            try (OutputStream os = conn.getOutputStream()) {
                os.write(query.getBytes(StandardCharsets.UTF_8));
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            }
        } catch (Exception e) {
            return "{\"errors\": \"" + e.getMessage() + "\"}";
        }
    }

    private static String pagarPorSocketTCP(String codigo) {
        try (
            Socket socket = new Socket("localhost", 5000);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println("PAGAR:" + codigo);
            return in.readLine();
        } catch (Exception e) {
            return "ERROR Socket: " + e.getMessage();
        }
    }
}
