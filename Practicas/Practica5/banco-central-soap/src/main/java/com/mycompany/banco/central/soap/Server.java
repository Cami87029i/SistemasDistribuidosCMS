/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.banco.central.soap;

/**
 *
 * @author usuario
 */
import jakarta.xml.ws.Endpoint;

public class Server {
    public static void main(String[] args) {
        String url = "http://localhost:8080/ws/cotizacion";
        Endpoint.publish(url, new CotizacionServiceImpl());
        System.out.println("Servicio SOAP Java corriendo en: " + url);
        System.out.println("WSDL disponible en: " + url + "?wsdl");
    }
}
