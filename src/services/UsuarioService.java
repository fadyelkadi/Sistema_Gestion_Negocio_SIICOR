package services;

import database.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UsuarioService {

    public void insertar(String usuario, String clave, String rol, String estado) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "INSERT INTO usuarios(usuario, clave, rol, estado) VALUES (?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, clave);
            ps.setString(3, rol);
            ps.setString(4, estado);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al insertar usuario: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void actualizar(int id, String usuario, String clave, String rol, String estado) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "UPDATE usuarios SET usuario = ?, clave = ?, rol = ?, estado = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, clave);
            ps.setString(3, rol);
            ps.setString(4, estado);
            ps.setInt(5, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar usuario: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void cambiarEstado(int id, String estado) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "UPDATE usuarios SET estado = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al cambiar estado del usuario: " + e.getMessage(), e);
        } finally {
            try {
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public boolean existeUsuario(String usuario) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                throw new RuntimeException("No se pudo conectar a la base de datos");
            }

            String sql = "SELECT id FROM usuarios WHERE usuario = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario);
            rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
