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
                + "id_lote INT NULL, "
                + "cantidad INT NOT NULL, "
                + "precio_venta_unitario DECIMAL(10,2) NOT NULL DEFAULT 0, "
                + "precio_compra_unitario DECIMAL(10,2) NOT NULL DEFAULT 0"
                + ")"
            );

            // Migración para la BD existente si le faltaba la columna
            try {
                stmt.execute("ALTER TABLE detalle_venta ADD COLUMN id_lote INT NULL AFTER id_producto");
            } catch (Exception ignore) {}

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
                + "costo_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.0, "
                + "estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'"
                + ")"
            );

            // Migración para la BD existente si le faltaba la columna
            try {
                stmt.execute("ALTER TABLE lotes ADD COLUMN costo_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.0");
            } catch (Exception ignore) {
                // Si la columna ya existe, fallará y lo ignoramos tranquilamente
            }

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
            // Insertar usuario admin por defecto si no existe
            stmt.execute(
                "INSERT IGNORE INTO usuarios (usuario, clave, rol, estado) "
                + "VALUES ('admin', 'admin', 'ADMINISTRADOR', 'ACTIVO')"
            );

            // Insertar usuario operador por defecto si no existe
            stmt.execute(
                "INSERT IGNORE INTO usuarios (usuario, clave, rol, estado) "
                + "VALUES ('operador', 'operador', 'OPERADOR', 'ACTIVO')"
            );

            // Insertar usuario supervisor por defecto si no existe
            stmt.execute(
                "INSERT IGNORE INTO usuarios (usuario, clave, rol, estado) "
                + "VALUES ('supervisor', 'supervisor', 'SUPERVISOR', 'ACTIVO')"
            );

            // Limpiar datos viejos de 2024 si existen para regenerar con el año actual
            try {
                java.sql.ResultSet checkOld = stmt.executeQuery("SELECT COUNT(*) FROM ventas WHERE YEAR(fecha) = 2024");
                if (checkOld.next() && checkOld.getInt(1) > 0) {
                    stmt.execute("DELETE FROM detalle_venta");
                    stmt.execute("DELETE FROM ventas");
                    stmt.execute("DELETE FROM productos");
                    System.out.println("Datos obsoletos de 2024 eliminados.");
                }
                checkOld.close();
            } catch (Exception e) {
                // Si falla por falta de tablas aún, no pasa nada, se crearán abajo
            }

            // Insertar datos simulados si la tabla de productos está vacía
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM productos");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO productos (codigo, categoria, nombre, precio_compra, precio, stock) VALUES " +
                             "('P001', 'Electrónica', 'Smartphone', 200, 300, 50), " +
                             "('P002', 'Electrónica', 'Laptop', 500, 800, 30), " +
                             "('P003', 'Muebles', 'Silla de Oficina', 40, 80, 15), " +
                             "('P004', 'Muebles', 'Escritorio', 80, 150, 8), " +
                             "('P005', 'Ropa', 'Camisa de Algodón', 10, 25, 200)");
                
                int anio = java.time.LocalDate.now().getYear();
                stmt.execute("INSERT INTO ventas (fecha, total) VALUES " +
                             "('" + anio + "-01-15 10:00:00', 1500), " +
                             "('" + anio + "-02-14 11:00:00', 2300), " +
                             "('" + anio + "-03-10 12:00:00', 1800), " +
                             "('" + anio + "-04-05 09:00:00', 1200), " +
                             "('" + anio + "-05-20 15:00:00', 2500), " +
                             "('" + anio + "-06-18 16:00:00', 3100)");

                java.time.LocalDate hoy = java.time.LocalDate.now();
                stmt.execute("INSERT INTO ventas (fecha, total) VALUES " +
                             "('" + hoy + " 08:30:00', 600), " +
                             "('" + hoy + " 10:15:00', 800), " +
                             "('" + hoy + " 14:45:00', 350)");

                // Necesitamos obtener los IDs reales de las ventas insertadas para asociar los detalles.
                // Haremos una asociación simple asumiendo IDs autoincrementales a partir de las últimas ventas.
                java.sql.ResultSet rsVentas = stmt.executeQuery("SELECT id FROM ventas ORDER BY id DESC LIMIT 3");
                int idHoy3 = 0, idHoy2 = 0, idHoy1 = 0;
                if (rsVentas.next()) idHoy3 = rsVentas.getInt(1); // La última (venta 9)
                if (rsVentas.next()) idHoy2 = rsVentas.getInt(1); // Venta 8
                if (rsVentas.next()) idHoy1 = rsVentas.getInt(1); // Venta 7
                rsVentas.close();

                if (idHoy1 > 0 && idHoy2 > 0 && idHoy3 > 0) {
                    stmt.execute("INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_venta_unitario, precio_compra_unitario) VALUES " +
                                 "(" + idHoy1 + ", 1, 2, 300, 200), " +
                                 "(" + idHoy2 + ", 2, 1, 800, 500), " +
                                 "(" + idHoy3 + ", 3, 3, 80, 40), " +
                                 "(" + idHoy3 + ", 5, 2, 25, 10)");
                }
                             
                System.out.println("Datos simulados del año actual insertados.");
            }

            // Migración para la BD existente: Si hay productos con stock pero sin lote, crearles un lote.
            java.sql.ResultSet rsLotesCheck = stmt.executeQuery("SELECT p.id, p.stock, p.precio_compra FROM productos p LEFT JOIN lotes l ON p.id = l.id_producto WHERE l.id IS NULL AND p.stock > 0");
            java.util.List<String> insertLotes = new java.util.ArrayList<>();
            while (rsLotesCheck.next()) {
                int idProd = rsLotesCheck.getInt("id");
                int stock = rsLotesCheck.getInt("stock");
                double precioC = rsLotesCheck.getDouble("precio_compra");
                insertLotes.add("(" + idProd + ", 'LOTE-MIG-" + idProd + "', NOW(), NULL, " + stock + ", " + stock + ", " + precioC + ", 'ACTIVO')");
            }
            rsLotesCheck.close();

            if (!insertLotes.isEmpty()) {
                String val = String.join(", ", insertLotes);
                stmt.execute("INSERT INTO lotes (id_producto, codigo_lote, fecha_ingreso, fecha_vencimiento, cantidad_inicial, cantidad_disponible, costo_unitario, estado) VALUES " + val);
                System.out.println("Lotes generados automáticamente para productos existentes sin lotes.");
            }
            rs.close();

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