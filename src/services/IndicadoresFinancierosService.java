package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class IndicadoresFinancierosService {

public Indicadores calcularIndicadoresTotales() {
    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    Indicadores ind = new Indicadores();

    try {
        conn = Conexion.conectar();

        if (conn == null) {
            throw new RuntimeException("No se pudo conectar a la base de datos");
        }

        String sql = "SELECT "
                + "COALESCE(SUM(d.cantidad * d.precio_venta_unitario), 0) AS total_vendido, "
                + "COALESCE(SUM(d.cantidad * d.precio_compra_unitario), 0) AS total_costo, "
                + "COALESCE(SUM(d.cantidad * (d.precio_venta_unitario - d.precio_compra_unitario)), 0) AS utilidad "
                + "FROM detalle_venta d";

        ps = conn.prepareStatement(sql);
        rs = ps.executeQuery();

        if (rs.next()) {
            ind.totalVendido = rs.getDouble("total_vendido");
            ind.totalCosto = rs.getDouble("total_costo");
            ind.utilidad = rs.getDouble("utilidad");
            ind.margen = ind.totalVendido > 0
                    ? (ind.utilidad / ind.totalVendido) * 100.0
                    : 0.0;
        }

    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Error al calcular indicadores totales: " + e.getMessage(), e);
    } finally {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    return ind;
}

public Indicadores calcularIndicadoresPorFecha(String inicio, String fin) {
    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    Indicadores ind = new Indicadores();

    try {
        conn = Conexion.conectar();

        if (conn == null) {
            throw new RuntimeException("No se pudo conectar a la base de datos");
        }

        String sql = "SELECT "
                + "COALESCE(SUM(d.cantidad * d.precio_venta_unitario), 0) AS total_vendido, "
                + "COALESCE(SUM(d.cantidad * d.precio_compra_unitario), 0) AS total_costo, "
                + "COALESCE(SUM(d.cantidad * (d.precio_venta_unitario - d.precio_compra_unitario)), 0) AS utilidad "
                + "FROM detalle_venta d "
                + "JOIN ventas v ON v.id = d.id_venta "
                + "WHERE v.fecha BETWEEN ? AND ?";

        ps = conn.prepareStatement(sql);
        ps.setString(1, inicio + " 00:00:00");
        ps.setString(2, fin + " 23:59:59");

        rs = ps.executeQuery();

        if (rs.next()) {
            ind.totalVendido = rs.getDouble("total_vendido");
            ind.totalCosto = rs.getDouble("total_costo");
            ind.utilidad = rs.getDouble("utilidad");
            ind.margen = ind.totalVendido > 0
                    ? (ind.utilidad / ind.totalVendido) * 100.0
                    : 0.0;
        }

    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Error al calcular indicadores por fecha: " + e.getMessage(), e);
    } finally {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    return ind;
}

public static class Indicadores {
    public double totalVendido;
    public double totalCosto;
    public double utilidad;
    public double margen;
}

}
