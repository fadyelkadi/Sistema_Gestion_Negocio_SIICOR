package database;

import java.sql.Connection;
import java.sql.Statement;

public class CrearTablas {

    public static void crear() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = Conexion.conectar();

            if (conn == null) {
                System.out.println("No se pudo conectar a la BD");
                return;
            }

            stmt = conn.createStatement();

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS productos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nombre VARCHAR(150) NOT NULL, "
                + "precio_compra DECIMAL(10,2) NOT NULL, "
                + "precio DECIMAL(10,2) NOT NULL, "
                + "stock INT NOT NULL"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS ventas ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "fecha DATETIME NOT NULL, "
                + "total DECIMAL(10,2) NOT NULL"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS detalle_venta ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_venta INT NOT NULL, "
                + "id_producto INT NOT NULL, "
                + "cantidad INT NOT NULL"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS fallas ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "descripcion TEXT NOT NULL, "
                + "fecha DATETIME NOT NULL, "
                + "estado VARCHAR(50) NOT NULL"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS usuarios ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "usuario VARCHAR(50) NOT NULL UNIQUE, "
                + "clave VARCHAR(255) NOT NULL"
                + ")"
            );

            System.out.println("Tablas creadas correctamente");

        } catch (Exception e) {
            System.out.println("Error al crear tablas");
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}