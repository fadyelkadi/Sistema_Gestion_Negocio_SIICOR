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
                + "codigo VARCHAR(50) NULL, "
                + "categoria VARCHAR(100) NULL, "
                + "nombre VARCHAR(150) NOT NULL, "
                + "precio_compra DECIMAL(10,2) NOT NULL, "
                + "precio DECIMAL(10,2) NOT NULL, "
                + "stock INT NOT NULL, "
                + "estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'"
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
                + "cantidad INT NOT NULL, "
                + "precio_venta_unitario DECIMAL(10,2) NOT NULL DEFAULT 0, "
                + "precio_compra_unitario DECIMAL(10,2) NOT NULL DEFAULT 0"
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
                + "clave VARCHAR(255) NOT NULL, "
                + "rol VARCHAR(30) NOT NULL DEFAULT 'OPERADOR', "
                + "estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS lotes ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_producto INT NOT NULL, "
                + "codigo_lote VARCHAR(50) NOT NULL, "
                + "fecha_ingreso DATETIME NOT NULL, "
                + "fecha_vencimiento DATE NULL, "
                + "cantidad_inicial INT NOT NULL, "
                + "cantidad_disponible INT NOT NULL, "
                + "estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS movimientos_inventario ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_producto INT NOT NULL, "
                + "tipo_movimiento VARCHAR(20) NOT NULL, "
                + "cantidad INT NOT NULL, "
                + "fecha DATETIME NOT NULL, "
                + "usuario VARCHAR(50) NULL, "
                + "observacion TEXT NULL"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS alertas_reorden ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "id_producto INT NOT NULL, "
                + "stock_minimo INT NOT NULL, "
                + "stock_actual INT NOT NULL, "
                + "fecha_generada DATETIME NOT NULL, "
                + "estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'"
                + ")"
            );

            stmt.execute(
                "CREATE TABLE IF NOT EXISTS auditoria_movimientos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "usuario VARCHAR(50) NOT NULL, "
                + "accion VARCHAR(100) NOT NULL, "
                + "tabla_afectada VARCHAR(50) NOT NULL, "
                + "fecha DATETIME NOT NULL, "
                + "detalle TEXT NULL"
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