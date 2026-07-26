package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class AuditoriaService {

    public void registrar(String usuario, String accion, String tabla, String detalle) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();
            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "INSERT INTO auditoria_movimientos(usuario, accion, tabla_afectada, fecha, detalle) "
                       + "VALUES (?, ?, ?, NOW(), ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, accion);
            ps.setString(3, tabla);
            ps.setString(4, detalle);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al registrar auditoría: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public DefaultTableModel consultar(String fechaInicio, String fechaFin, String usuario, String tabla, String accion) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Usuario", "Acción", "Tabla", "Fecha", "Detalle"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            conn = Conexion.conectar();
            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            StringBuilder sql = new StringBuilder(
                "SELECT id, usuario, accion, tabla_afectada, fecha, detalle "
              + "FROM auditoria_movimientos WHERE 1=1"
            );

            List<Object> params = new ArrayList<>();

            if (fechaInicio != null && !fechaInicio.trim().isEmpty()
                    && fechaFin != null && !fechaFin.trim().isEmpty()) {
                if (!fechaInicio.matches("\\d{4}-\\d{2}-\\d{2}") || !fechaFin.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    throw new IllegalArgumentException("Formato de fecha inválido. Use YYYY-MM-DD");
                }
                sql.append(" AND fecha BETWEEN ? AND ?");
                params.add(fechaInicio.trim() + " 00:00:00");
                params.add(fechaFin.trim() + " 23:59:59");
            }

            if (usuario != null && !usuario.trim().isEmpty()) {
                sql.append(" AND usuario LIKE ?");
                params.add("%" + usuario.trim() + "%");
            }

            if (tabla != null && !tabla.trim().isEmpty()) {
                sql.append(" AND tabla_afectada LIKE ?");
                params.add("%" + tabla.trim() + "%");
            }

            if (accion != null && !accion.trim().isEmpty()) {
                sql.append(" AND accion LIKE ?");
                params.add("%" + accion.trim() + "%");
            }

            sql.append(" ORDER BY fecha DESC");

            ps = conn.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            rs = ps.executeQuery();

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("usuario"),
                    rs.getString("accion"),
                    rs.getString("tabla_afectada"),
                    rs.getString("fecha"),
                    rs.getString("detalle")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al consultar auditoría: " + e.getMessage(), e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return modelo;
    }
}