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

            conn.setAutoCommit(false);

            String sql = "INSERT INTO productos(nombre, precio, precio_compra, stock) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setDouble(2, precioVenta);
            ps.setDouble(3, precioCompra);
            ps.setInt(4, stock);
            ps.executeUpdate();

            java.sql.ResultSet rs = ps.getGeneratedKeys();
            int idProd = -1;
            if (rs.next()) {
                idProd = rs.getInt(1);
            }
            rs.close();
            ps.close();

            if (idProd != -1 && stock > 0) {
                String sqlLote = "INSERT INTO lotes(id_producto, codigo_lote, fecha_ingreso, cantidad_inicial, cantidad_disponible, costo_unitario, estado) " +
                                 "VALUES (?, ?, NOW(), ?, ?, ?, 'ACTIVO')";
                PreparedStatement psLote = conn.prepareStatement(sqlLote);
                psLote.setInt(1, idProd);
                psLote.setString(2, "LOTE-INI-" + idProd);
                psLote.setInt(3, stock);
                psLote.setInt(4, stock);
                psLote.setDouble(5, precioCompra);
                psLote.executeUpdate();
                psLote.close();
            }

            new AuditoriaService().registrar(util.Session.getUsuarioLogueado(), "CREACION INVENTARIO", "productos", "Producto '" + nombre + "' creado con stock inicial: " + stock);

            conn.commit();
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            throw new RuntimeException("Error al insertar producto: " + e.getMessage(), e);
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public void actualizar(int id, String nombre, double precioCompra, double precioVenta, int stock) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();
            if (conn == null) throw new RuntimeException("No se pudo conectar a la base de datos");
            
            conn.setAutoCommit(false);

            String sql = "UPDATE productos SET nombre = ?, precio = ?, precio_compra = ?, stock = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setDouble(2, precioVenta);
            ps.setDouble(3, precioCompra);
            ps.setInt(4, stock);
            ps.setInt(5, id);
            ps.executeUpdate();
            ps.close();

            // Sync lotes
            String sqlLotesTotal = "SELECT SUM(cantidad_disponible) FROM lotes WHERE id_producto = ?";
            PreparedStatement psLotesTotal = conn.prepareStatement(sqlLotesTotal);
            psLotesTotal.setInt(1, id);
            java.sql.ResultSet rsLotesTotal = psLotesTotal.executeQuery();
            int loteTotal = 0;
            if (rsLotesTotal.next()) {
                loteTotal = rsLotesTotal.getInt(1);
            }
            rsLotesTotal.close();
            psLotesTotal.close();

            int diff = stock - loteTotal;

            if (diff > 0) {
                String sqlLote = "INSERT INTO lotes(id_producto, codigo_lote, fecha_ingreso, cantidad_inicial, cantidad_disponible, costo_unitario, estado) " +
                                 "VALUES (?, ?, NOW(), ?, ?, ?, 'ACTIVO')";
                PreparedStatement psLote = conn.prepareStatement(sqlLote);
                psLote.setInt(1, id);
                psLote.setString(2, "AJUSTE");
                psLote.setInt(3, diff);
                psLote.setInt(4, diff);
                psLote.setDouble(5, precioCompra);
                psLote.executeUpdate();
                psLote.close();
            } else if (diff < 0) {
                int aDescontar = Math.abs(diff);
                String sqlLotesDisponibles = "SELECT id, cantidad_disponible FROM lotes WHERE id_producto = ? AND cantidad_disponible > 0 ORDER BY fecha_ingreso ASC, id ASC";
                PreparedStatement psDisp = conn.prepareStatement(sqlLotesDisponibles);
                psDisp.setInt(1, id);
                java.sql.ResultSet rsDisp = psDisp.executeQuery();
                
                while (rsDisp.next() && aDescontar > 0) {
                    int idLote = rsDisp.getInt("id");
                    int disp = rsDisp.getInt("cantidad_disponible");
                    int descontarLote = Math.min(disp, aDescontar);
                    
                    String sqlUpdateLote = "UPDATE lotes SET cantidad_disponible = cantidad_disponible - ?, " +
                                           "estado = CASE WHEN (cantidad_disponible - ?) <= 0 THEN 'AGOTADO' ELSE 'ACTIVO' END " +
                                           "WHERE id = ?";
                    PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateLote);
                    psUpdate.setInt(1, descontarLote);
                    psUpdate.setInt(2, descontarLote);
                    psUpdate.setInt(3, idLote);
                    psUpdate.executeUpdate();
                    psUpdate.close();
                    
                    aDescontar -= descontarLote;
                }
                rsDisp.close();
                psDisp.close();
            }

            new AuditoriaService().registrar(util.Session.getUsuarioLogueado(), "EDICION INVENTARIO", "productos", "Producto ID " + id + " modificado (Stock: " + stock + ")");

            conn.commit();
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar producto: " + e.getMessage(), e);
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (Exception e) { e.printStackTrace(); }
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

            new AuditoriaService().registrar(util.Session.getUsuarioLogueado(), "ELIMINACION INVENTARIO", "productos", "Producto ID " + id + " eliminado");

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