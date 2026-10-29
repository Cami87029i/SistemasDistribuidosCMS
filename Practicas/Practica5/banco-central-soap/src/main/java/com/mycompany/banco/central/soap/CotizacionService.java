/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.banco.central.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService
public interface CotizacionService {

    @WebMethod
    String obtenerCotizacion(@WebParam(name = "fecha") String fecha);

    @WebMethod
    String registrarCotizacion(
        @WebParam(name = "fecha") String fecha, 
        @WebParam(name = "monto") double monto
    );
}