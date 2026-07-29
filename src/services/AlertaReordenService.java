package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AlertaReordenService {

    private static final int STOCK_MINIMO_DEFAULT = 10;

    public void generarAlertasAutomaticas() {
        Connection conn = null;
        PreparedStatement psSelect = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sqlSelect = "SELECT id, stock FROM productos WHERE stock <= ?";
            psSelect = conn.prepareStatement(sqlSelect);
            psSelect.setInt(1, STOCK_MINIMO_DEFAULT);
            rs = psSelect.executeQuery();

            while (rs.next()) {
                int idProducto = rs.getInt("id");
                int stockActual = rs.getInt("stock");

                if (!existeAlertaPendiente(conn, idProducto)) {
                    insertarAlerta(conn, idProducto, STOCK_MINIMO_DEFAULT, stockActual);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al generar alertas: " + e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (psSelect != null) psSelect.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void insertarAlertaManual(int idProducto, int stockMinimo, int stockActual) {
        Connection conn = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            if (!existeAlertaPendiente(conn, idProducto)) {
                insertarAlerta(conn, idProducto, stockMinimo, stockActual);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al insertar alerta manual: " + e.getMessage(), e);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void marcarComoAtendida(int idAlerta) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "UPDATE alertas_reorden SET estado = 'ATENDIDA' WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idAlerta);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar alerta: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private boolean existeAlertaPendiente(Connection conn, int idProducto) throws Exception {
        String sql = "SELECT COUNT(*) FROM alertas_reorden WHERE id_producto = ? AND estado = 'PENDIENTE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void insertarAlerta(Connection conn, int idProducto, int stockMinimo, int stockActual) throws Exception {
        String sql = "INSERT INTO alertas_reorden(id_producto, stock_minimo, stock_actual, fecha_generada, estado) "
                   + "VALUES (?, ?, ?, NOW(), 'PENDIENTE')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setInt(2, stockMinimo);
            ps.setInt(3, stockActual);
            ps.executeUpdate();
        }
    }

    public int obtenerCantidadAlertasPendientes() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int count = 0;
        try {
            conn = Conexion.conectar();
            if (conn != null) {
                String sql = "SELECT COUNT(*) FROM alertas_reorden WHERE estado = 'PENDIENTE'";
                ps = conn.prepareStatement(sql);
                rs = ps.executeQuery();
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return count;
    }
}