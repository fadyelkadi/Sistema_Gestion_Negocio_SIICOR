package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MovimientoInventarioService {

    private static final int STOCK_MINIMO_DEFAULT = 10;

    public void registrarEntrada(int idProducto, int cantidad, String usuario, String observacion) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();
            conn.setAutoCommit(false);

            actualizarStock(conn, idProducto, cantidad, true);
            insertarMovimiento(conn, idProducto, "ENTRADA", cantidad, usuario, observacion);
            registrarAuditoria(conn, usuario, "ENTRADA INVENTARIO", "productos",
                    "Producto ID " + idProducto + ", cantidad " + cantidad);

            conn.commit();

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Error al registrar entrada: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void registrarSalida(int idProducto, int cantidad, String usuario, String observacion) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        Connection conn = null;

        try {
            conn = Conexion.conectar();
            conn.setAutoCommit(false);

            int stockActual = obtenerStockActual(conn, idProducto);

            if (cantidad > stockActual) {
                throw new IllegalArgumentException("Stock insuficiente. Disponible: " + stockActual);
            }

            actualizarStock(conn, idProducto, cantidad, false);
            insertarMovimiento(conn, idProducto, "SALIDA", cantidad, usuario, observacion);
            verificarAlertaReorden(conn, idProducto);
            registrarAuditoria(conn, usuario, "SALIDA INVENTARIO", "productos",
                    "Producto ID " + idProducto + ", cantidad " + cantidad);

            conn.commit();

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Error al registrar salida: " + e.getMessage(), e);
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private int obtenerStockActual(Connection conn, int idProducto) throws Exception {
        String sql = "SELECT stock FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("El producto no existe");
                }
                return rs.getInt("stock");
            }
        }
    }

    private void actualizarStock(Connection conn, int idProducto, int cantidad, boolean esEntrada) throws Exception {
        String sql = esEntrada
                ? "UPDATE productos SET stock = stock + ? WHERE id = ?"
                : "UPDATE productos SET stock = stock - ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        }
    }

    private void insertarMovimiento(Connection conn, int idProducto, String tipo, int cantidad, String usuario, String observacion) throws Exception {
        String sql = "INSERT INTO movimientos_inventario(id_producto, tipo_movimiento, cantidad, fecha, usuario, observacion) "
                   + "VALUES (?, ?, ?, NOW(), ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setString(2, tipo);
            ps.setInt(3, cantidad);
            ps.setString(4, usuario);
            ps.setString(5, observacion);
            ps.executeUpdate();
        }
    }

    private void verificarAlertaReorden(Connection conn, int idProducto) throws Exception {
        String sqlStock = "SELECT stock, nombre FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
            ps.setInt(1, idProducto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int stockActual = rs.getInt("stock");

                    if (stockActual <= STOCK_MINIMO_DEFAULT) {
                        String sqlAlerta = "INSERT INTO alertas_reorden(id_producto, stock_minimo, stock_actual, fecha_generada, estado) "
                                         + "VALUES (?, ?, ?, NOW(), 'PENDIENTE')";
                        try (PreparedStatement psAlerta = conn.prepareStatement(sqlAlerta)) {
                            psAlerta.setInt(1, idProducto);
                            psAlerta.setInt(2, STOCK_MINIMO_DEFAULT);
                            psAlerta.setInt(3, stockActual);
                            psAlerta.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    private void registrarAuditoria(Connection conn, String usuario, String accion, String tabla, String detalle) throws Exception {
        String sql = "INSERT INTO auditoria_movimientos(usuario, accion, tabla_afectada, fecha, detalle) "
                   + "VALUES (?, ?, ?, NOW(), ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, accion);
            ps.setString(3, tabla);
            ps.setString(4, detalle);
            ps.executeUpdate();
        }
    }
}