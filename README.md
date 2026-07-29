# Sistema de Gestión de Negocio - SIICOR

**SIICOR** es una aplicación de escritorio desarrollada en Java diseñada para administrar y gestionar eficientemente las operaciones de un negocio. Cuenta con una interfaz gráfica moderna (basada en Java Swing) y un sistema robusto de control de acceso por roles (RBAC) para proteger las diferentes áreas del sistema.

---

## 🚀 Características Principales

- **Dashboard Interactivo:** Panel de control con gráficas (ventas, rendimiento, top de productos) y resúmenes financieros en tiempo real.
- **Gestión de Inventario:** Creación, edición, eliminación y búsqueda de productos. Control estricto de existencias (stock) y lotes.
- **Gestión de Ventas:** Registro de órdenes, generación de ventas (que afectan automáticamente el stock del inventario) y visualización del historial de transacciones.
- **Alertas de Reorden:** Notificaciones automáticas cuando el stock de un producto cae por debajo de su límite mínimo, optimizando la cadena de suministro.
- **Control de Usuarios y Roles (RBAC):** Restricciones dinámicas de interfaz y acceso a módulos según el rol (Administrador, Supervisor, Operador).
- **Registro de Auditoría:** Trazabilidad de las acciones críticas (quién modificó un producto, quién registró una venta, etc.).
- **Reportes:** Generación de informes financieros y operativos.
- **Manejo de Fallas:** Módulo dedicado para el registro de incidencias del sistema.

---

## 🛠️ Tecnologías y Requisitos

- **Lenguaje:** Java 17 o superior.
- **Interfaz de Usuario (UI):** Java Swing (con diseño personalizado moderno, bordes redondeados y tipografía Segoe UI).
- **Base de Datos:** MySQL Server.
- **Librerías Externas:** `mysql-connector-java` (Controlador JDBC).

---

## ⚙️ Instalación y Configuración

### 1. Preparar la Base de Datos
1. Asegúrate de tener **MySQL Server** instalado y corriendo en el puerto por defecto (`3306`).
2. El sistema intentará conectarse usando el usuario `root` sin contraseña.
   - Si tu configuración de MySQL es diferente, debes abrir el archivo `src/database/Conexion.java` y modificar las credenciales:
     ```java
     private static final String USER = "tu_usuario";
     private static final String PASSWORD = "tu_contraseña";
     ```
3. **No necesitas crear la base de datos ni las tablas manualmente.** El sistema está configurado para crear automáticamente la base de datos `negocio` y todas sus tablas (`usuarios`, `productos`, `ventas`, `alertas_reorden`, `auditoria`, etc.) la primera vez que se ejecuta.

### 2. Compilar el Proyecto (Línea de Comandos)
Abre tu terminal en la carpeta raíz del proyecto y ejecuta el siguiente comando para compilar el código fuente y colocar los archivos compilados en la carpeta `bin`:

```bash
javac -d bin -sourcepath src src\ui\Main.java
```
*(Nota: Asegúrate de incluir el conector de MySQL en tu `CLASSPATH` si es necesario, o usa tu IDE favorito como Eclipse/IntelliJ que maneja las dependencias automáticamente)*.

### 3. Ejecutar la Aplicación
Una vez compilado, puedes iniciar el sistema con:

```bash
java -cp "bin;lib/*" ui.Main
```
*(Reemplaza `lib/*` por la ruta a tu archivo `.jar` del conector de MySQL si tu estructura es diferente)*.

---

## 🔐 Cuentas Predeterminadas (Roles)

Cuando el sistema crea la base de datos por primera vez, inserta automáticamente 3 cuentas de prueba con diferentes niveles de acceso. Utilízalas para iniciar sesión:

| Usuario | Contraseña | Rol | Permisos |
| :--- | :--- | :--- | :--- |
| `admin` | `admin` | **ADMINISTRADOR** | Acceso total a todos los módulos. Puede gestionar usuarios, ver reportes, auditar el sistema y borrar datos. |
| `supervisor` | `supervisor` | **SUPERVISOR** | Gestión completa del inventario y ventas. Puede ver alertas, fallas, auditoría y reportes. No tiene acceso a la gestión de usuarios. |
| `operador` | `operador` | **OPERADOR** | Acceso de solo lectura al inventario y a la lista de ventas. El panel (dashboard) principal oculta acciones administrativas. El menú lateral bloquea el acceso a Usuarios, Auditoría, Alertas y Reportes. |

---

## 📂 Estructura del Código

El proyecto sigue un patrón estructurado en capas (MVC adaptado para Swing):

- `src/ui/`: Contiene todas las Vistas (Ventanas, Paneles y Componentes UI personalizados). 
- `src/services/`: Contiene la lógica de negocio (por ejemplo, `UsuarioService.java`, `AlertaReordenService.java`). Las vistas instancian estos servicios en lugar de llamar a la DB directamente.
- `src/database/`: Contiene la clase `Conexion.java` y `CrearTablas.java` para el manejo centralizado de JDBC y la inicialización del esquema.
- `src/util/`: Clases utilitarias, como `Session.java` para almacenar los datos del usuario logueado en tiempo de ejecución de manera estática.

---

*Desarrollado para optimizar los flujos operativos de control de existencias, facturación y monitoreo de inventarios.*
