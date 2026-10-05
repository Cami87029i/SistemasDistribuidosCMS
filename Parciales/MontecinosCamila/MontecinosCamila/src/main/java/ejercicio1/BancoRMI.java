/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package ejercicio1;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 *
 * @author PC
 */
public class BancoRMI{
      public static void main(String[] a) throws Exception {
    Registry reg = LocateRegistry.createRegistry(1099);
    reg.rebind("Suma", new Banco());
}

}
//implementa los metodos remotos