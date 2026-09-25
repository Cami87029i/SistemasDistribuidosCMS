/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ejercicio1;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 *
 * @author PC
 */
public interface BancoRMI extends Remote{
    pagoDebitar consultarDebitar(String pasaporte, double montoUSD) throws RemoteException;
    String consultarSaldo(String pasaporte, double montoUSD) throws RemoteException;

    public static class pagoDebitar {

        public void pagoDebitar(String pasaporte,double montoUSD, double saldo ) {
            if(montoUSD > 1000){
                System.out.println("RIESGO ALTO");
            }else{
                if(saldo < 180){
                    System.out.println("RIESGO BAJO, SALDO INSUFICIENTE");
                }else{
                    System.out.println("RIESGO BAJO, SALDO SUFICIENTE");
                }
            }
        }
    }

 
}
