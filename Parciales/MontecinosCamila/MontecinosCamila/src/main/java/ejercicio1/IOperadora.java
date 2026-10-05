/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.rmi.Remote;

/**
 *
 * @author usuario
 */
public interface IOperadora extends Remote {
    public  Voucher ComprarTour(String pasaporte, String codigoTour, int personas){
        String migracion= consultarMigracion("pasaporte: " +pasaporte);
        double precio=0f;
        String [] respuesta = migracion.split(":");
        if(respuesta[1].equals("Valido")){
            if(respuesta[1].equals("BOLIVIA")){
                precio= personas*180*5f;
            }else{
                precio= personas *180;
            }
        }
        
    }
}
