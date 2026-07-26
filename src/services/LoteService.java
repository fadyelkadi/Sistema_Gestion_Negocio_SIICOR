package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoteService {

    private static final int STOCK_MINIMO_DEFAULT = 10;

    public void registrarEntradaConLote(
            int idProducto,
            String codigoLote,
            String fechaVencimiento,
            int cantidad,
            double costoUnitario,
            String usuario,
            String observacion) {

        Connection conn = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            conn.setAutoCommit(false);

            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
            }

            String sqlLote = "INSERT INTO lotes("
                    + "id_producto, codigo_lote, fecha_ingreso, fecha_vencimiento, "
                    + "cantidad_inicial, cantidad_disponible, costo_unitario, estado"
                    + ") VALUES (?, ?, NOW(), ?, ?, ?, ?, 'ACTIVO')";

            PreparedStatement psLote = conn.prepareStatement(sqlLote);
            psLote.setInt(1, idProducto);
            psLote.setString(2, codigoLote);

            if (fechaVencimiento == null || fechaVencimiento.trim().isEmpty()) {
                psLote.setNull(3, java.sql.Types.DATE);
            } else {
                psLote.setDate(3, java.sql.Date.valueOf(fechaVencimiento.trim()));
            }

            psLote.setInt(4, cantidad);
            psLote.setInt(5, cantidad);
            psLote.setDouble(6, costoUnitario);
            psLote.executeUpdate();
            psLote.close();

            String sqlStock = "UPDATE productos SET stock = stock + ? WHERE id = ?";
            PreparedStatement psStock = conn.prepareStatement(sqlStock);
            psStock.setInt(1, cantidad);
            psStock.setInt(2, idProducto);
            psStock.executeUpdate();
            psStock.close();

            registrarMovimiento(conn, idProducto, "ENTRADA", cantidad, usuario, observacion);
            registrarAuditoria(conn, usuario, "ENTRADA DE INVENTARIO", "lotes",
                    "Producto ID " + idProducto + ", lote " + codigoLote + ", cantidad " + cantidad);

            verificarAlertaReorden(conn, idProducto);

            conn.commit();

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Error al registrar entrada PEPS: " + e.getMessage(), e);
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

    public void registrarSalidaManualPEPS(int idProducto, int cantidad, String usuario, String observacion) {
        Connection conn = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            conn.setAutoCommit(false);

            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
            }

            int stockActual = obtenerStockActual(conn, idProducto);

            if (cantidad > stockActual) {
                throw new IllegalArgumentException("Stock insuficiente. Disponible: " + stockActual);
            }

            consumirLotesPEPS(conn, idProducto, cantidad, 0, 0.0, false);

            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";
            PreparedStatement psStock = conn.prepareStatement(sqlStock);
            psStock.setInt(1, cantidad);
            psStock.setInt(2, idProducto);
            psStock.executeUpdate();
            psStock.close();

            registrarMovimiento(conn, idProducto, "SALIDA", cantidad, usuario, observacion);
            registrarAuditoria(conn, usuario, "SALIDA DE INVENTARIO", "lotes",
                    "Producto ID " + idProducto + ", cantidad " + cantidad);

            verificarAlertaReorden(conn, idProducto);

            conn.commit();

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("Error al registrar salida PEPS: " + e.getMessage(), e);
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

    public void registrarVentaPEPS(
            Connection conn,
            int idVenta,
            int idProducto,
            int cantidad,
            double precioVentaUnitario,
            String usuario) throws Exception {

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        int stockActual = obtenerStockActual(conn, idProducto);

        if (cantidad > stockActual) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + stockActual);
        }

        consumirLotesPEPS(conn, idProducto, cantidad, idVenta, precioVentaUnitario, true);

        String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";
        PreparedStatement psStock = conn.prepareStatement(sqlStock);
        psStock.setInt(1, cantidad);
        psStock.setInt(2, idProducto);
        psStock.executeUpdate();
        psStock.close();

        registrarMovimiento(conn, idProducto, "VENTA", cantidad, usuario, "Salida por venta");
        registrarAuditoria(conn, usuario, "VENTA PEPS", "detalle_venta",
                "Venta ID " + idVenta + ", Producto ID " + idProducto + ", cantidad " + cantidad);
    }

    private void consumirLotesPEPS(
            Connection conn,
            int idProducto,
            int cantidadTotal,
            int idVenta,
            double precioVentaUnitario,
            boolean registrarDetalleVenta) throws Exception {

        String sql = "SELECT id, cantidad_disponible, costo_unitario "
                   + "FROM lotes "
                   + "WHERE id_producto = ? AND cantidad_disponible > 0 "
                   + "ORDER BY fecha_ingreso ASC, fecha_vencimiento ASC, id ASC";

        int restante = cantidadTotal;
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, idProducto);

        ResultSet rs = ps.executeQuery();

        while (rs.next() && restante > 0) {
            int idLote = rs.getInt("id");
            int disponible = rs.getInt("cantidad_disponible");
            double costoUnitario = rs.getDouble("costo_unitario");

            int usar = Math.min(restante, disponible);

            if (registrarDetalleVenta) {
                String sqlDetalle = "INSERT INTO detalle_venta("
                        + "id_venta, id_producto, id_lote, cantidad, "
                        + "precio_venta_unitario, precio_compra_unitario"
                        + ") VALUES (?, ?, ?, ?, ?, ?)";

                PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                psDetalle.setInt(1, idVenta);
                psDetalle.setInt(2, idProducto);
                psDetalle.setInt(3, idLote);
                psDetalle.setInt(4, usar);
                psDetalle.setDouble(5, precioVentaUnitario);
                psDetalle.setDouble(6, costoUnitario);
                psDetalle.executeUpdate();
                psDetalle.close();
            }

            String sqlUpdateLote = "UPDATE lotes "
                    + "SET cantidad_disponible = cantidad_disponible - ?, "
                    + "estado = CASE "
                    + "WHEN (cantidad_disponible - ?) <= 0 THEN 'AGOTADO' "
                    + "ELSE 'ACTIVO' END "
                    + "WHERE id = ?";

            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateLote);
            psUpdate.setInt(1, usar);
            psUpdate.setInt(2, usar);
            psUpdate.setInt(3, idLote);
            psUpdate.executeUpdate();
            psUpdate.close();

            restante -= usar;
        }

        rs.close();
        ps.close();

        if (restante > 0) {
            throw new Exception("No hay lotes suficientes para cubrir la operación");
        }
    }

    private int obtenerStockActual(Connection conn, int idProducto) throws Exception {
        String sql = "SELECT stock FROM productos WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, idProducto);

        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            rs.close();
            ps.close();
            throw new Exception("El producto no existe");
        }

        int stock = rs.getInt("stock");
        rs.close();
        ps.close();
        return stock;
    }

    private void registrarMovimiento(Connection conn, int idProducto, String tipo, int cantidad, String usuario, String observacion) throws Exception {
        String sql = "INSERT INTO movimientos_inventario("
                   + "id_producto, tipo_movimiento, cantidad, fecha, usuario, observacion"
                   + ") VALUES (?, ?, ?, NOW(), ?, ?)";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, idProducto);
        ps.setString(2, tipo);
        ps.setInt(3, cantidad);
        ps.setString(4, usuario);
        ps.setString(5, observacion);
        ps.executeUpdate();
        ps.close();
    }

    private void registrarAuditoria(Connection conn, String usuario, String accion, String tabla, String detalle) throws Exception {
        String sql = "INSERT INTO auditoria_movimientos("
                   + "usuario, accion, tabla_afectada, fecha, detalle"
                   + ") VALUES (?, ?, ?, NOW(), ?)";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, usuario);
        ps.setString(2, accion);
        ps.setString(3, tabla);
        ps.setString(4, detalle);
        ps.executeUpdate();
        ps.close();
    }

    private void verificarAlertaReorden(Connection conn, int idProducto) throws Exception {
        String sqlStock = "SELECT stock FROM productos WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sqlStock);
        ps.setInt(1, idProducto);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            int stockActual = rs.getInt("stock");

            if (stockActual <= STOCK_MINIMO_DEFAULT) {
                String check = "SELECT COUNT(*) FROM alertas_reorden WHERE id_producto = ? AND estado = 'PENDIENTE'";
                PreparedStatement psCheck = conn.prepareStatement(check);
                psCheck.setInt(1, idProducto);

                ResultSet rsCheck = psCheck.executeQuery();
                if (rsCheck.next() && rsCheck.getInt(1) == 0) {
                    String insert = "INSERT INTO alertas_reorden(id_producto, stock_minimo, stock_actual, fecha_generada, estado) "
                                  + "VALUES (?, ?, ?, NOW(), 'PENDIENTE')";
                    PreparedStatement psInsert = conn.prepareStatement(insert);
                    psInsert.setInt(1, idProducto);
                    psInsert.setInt(2, STOCK_MINIMO_DEFAULT);
                    psInsert.setInt(3, stockActual);
                    psInsert.executeUpdate();
                    psInsert.close();
                }

                rsCheck.close();
                psCheck.close();
            }
        }

        rs.close();
        ps.close();
    }
}