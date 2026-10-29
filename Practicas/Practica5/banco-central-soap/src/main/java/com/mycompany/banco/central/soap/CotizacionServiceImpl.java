/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.banco.central.soap;

/**
 *
 * @author usuario
 */
import jakarta.jws.WebService;
import java.sql.*;

@WebService(endpointInterface = "com.mycompany.banco.central.soap.CotizacionService")
public class CotizacionServiceImpl implements CotizacionService {

    private Connection conectar() throws SQLException {
        // Conexión a la misma base de datos MySQL de Laravel
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/banco_central_graphql", "root", "");
    }

    @Override
    public String obtenerCotizacion(String fecha) {
        try (Connection conn = conectar()) {
            String sql = "SELECT cotizacion, cotizacion_oficial FROM cotizacions WHERE fecha = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, fecha);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return "Fecha: " + fecha + " | Cotización: " + rs.getDouble("cotizacion") + " | Oficial: " + rs.getDouble("cotizacion_oficial");
            } else {
                return "Error: No se encontró la cotización para la fecha " + fecha;
            }
        } catch (Exception e) {
            return "Error en la base de datos: " + e.getMessage();
        }
    }

    @Override
    public String registrarCotizacion(String fecha, double monto) {
        try (Connection conn = conectar()) {
            // Validar duplicados por fecha
            String verificarSql = "SELECT id FROM cotizacions WHERE fecha = ?";
            PreparedStatement verificarStmt = conn.prepareStatement(verificarSql);
            verificarStmt.setString(1, fecha);
            ResultSet rs = verificarStmt.executeQuery();

            if (rs.next()) {
                return "Error: Ya existe una cotización registrada para la fecha " + fecha;
            }

            // Insertar nueva cotización con la tasa oficial fija de 6.97
            String sql = "INSERT INTO cotizacions (fecha, cotizacion, cotizacion_oficial) VALUES (?, ?, 6.97)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, fecha);
            stmt.setDouble(2, monto);
            stmt.executeUpdate();

            return "Éxito: Cotización registrada correctamente para la fecha " + fecha;
        } catch (SQLException e) {
            return "Error al registrar: " + e.getMessage();
        }
    }
}
