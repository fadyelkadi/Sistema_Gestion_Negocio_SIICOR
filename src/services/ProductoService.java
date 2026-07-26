package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ProductoService {

    public void insertar(String nombre, double precioCompra, double precioVenta, int stock) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "INSERT INTO productos(nombre, precio, precio_compra, stock) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setDouble(2, precioVenta);
            ps.setDouble(3, precioCompra);
            ps.setInt(4, stock);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al insertar producto: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void actualizar(int id, String nombre, double precioCompra, double precioVenta, int stock) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "UPDATE productos SET nombre = ?, precio = ?, precio_compra = ?, stock = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setDouble(2, precioVenta);
            ps.setDouble(3, precioCompra);
            ps.setInt(4, stock);
            ps.setInt(5, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar producto: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void eliminar(int id) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "DELETE FROM productos WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al eliminar producto: " + e.getMessage(), e);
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