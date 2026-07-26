package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class FallaService {

    public static void registrar(String descripcion) {
        registrar(descripcion, "PENDIENTE");
    }

    public static void registrar(String descripcion, String estado) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "INSERT INTO fallas(descripcion, fecha, estado) VALUES (?, NOW(), ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, descripcion);
            ps.setString(2, estado);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al registrar falla: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}