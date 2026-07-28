package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import services.LoteService;
import services.ProductoService;

public class InventarioView extends JFrame {

    private JPopupMenu popup;
    private JList<String> listaSugerencias;
    private int indiceSeleccion = 0;

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelIzquierdo;
    private JPanel panelDerecho;
    private JPanel panelAcciones;
    private JSplitPane splitPane;

    private JTextField txtBuscar;
    private JTextField txtNombre;
    private JTextField txtPrecioCompra;
    private JTextField txtPrecio;
    private JTextField txtStock;

    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnEntrada;
    private JButton btnSalida;
    private JButton btnVolver;

    private JTable tablaProductos;
    private JScrollPane scrollTabla;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private JLabel lblNombre;
    private JLabel lblPrecioCompra;
    private JLabel lblPrecioVenta;
    private JLabel lblStock;

    public InventarioView() {
        initComponents();
        configurarVentana();
        configurarTabla();
        configurarBuscador();
        cargarProductos();
    }

    private void configurarVentana() {
        setTitle("SIICOR - Inventario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1250, 760));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout(0, 0));
        panelCabecera = new JPanel(new BorderLayout(20, 0));
        panelContenido = new JPanel(new BorderLayout(0, 0));
        panelIzquierdo = new JPanel();
        panelDerecho = new JPanel(new BorderLayout());
        panelAcciones = new JPanel(new GridLayout(3, 2, 12, 12));
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        txtBuscar = new JTextField();
        txtNombre = new JTextField();
        txtPrecioCompra = new JTextField();
        txtPrecio = new JTextField();
        txtStock = new JTextField();

        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnEntrada = new JButton("Entrada");
        btnSalida = new JButton("Salida");
        btnVolver = new JButton("Volver");

        tablaProductos = new JTable();
        scrollTabla = new JScrollPane(tablaProductos);

        lblTitulo = new JLabel("SIICOR - Inventario");
        lblSubtitulo = new JLabel("Gestión de productos, movimientos y control de stock");

        lblNombre = new JLabel("NOMBRE PRODUCTO");
        lblPrecioCompra = new JLabel("PRECIO COMPRA");
        lblPrecioVenta = new JLabel("PRECIO VENTA");
        lblStock = new JLabel("STOCK");

        setContentPane(panelPrincipal);

        panelPrincipal.setBackground(new Color(240, 242, 245));

        panelCabecera.setBackground(new Color(25, 30, 36));
        panelCabecera.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(Color.WHITE);

        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(220, 220, 220));

        JPanel tituloPanel = new JPanel();
        tituloPanel.setOpaque(false);
        tituloPanel.setLayout(new javax.swing.BoxLayout(tituloPanel, javax.swing.BoxLayout.Y_AXIS));
        tituloPanel.add(lblTitulo);
        tituloPanel.add(lblSubtitulo);

        txtBuscar.setPreferredSize(new Dimension(360, 34));
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBuscar.setToolTipText("Buscar producto...");
        txtBuscar.addActionListener(evt -> txtBuscarActionPerformed());
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBuscarKeyPressed(evt);
            }

            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });

        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVolver.setBackground(new Color(52, 58, 64));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btnVolver.addActionListener(evt -> btnVolverActionPerformed());

        JPanel searchPanel = new JPanel(new BorderLayout(0, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(txtBuscar, BorderLayout.CENTER);

        panelCabecera.add(btnVolver, BorderLayout.WEST);
        panelCabecera.add(tituloPanel, BorderLayout.CENTER);
        panelCabecera.add(searchPanel, BorderLayout.EAST);

        panelIzquierdo.setBackground(new Color(240, 242, 245));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelIzquierdo.setLayout(new javax.swing.BoxLayout(panelIzquierdo, javax.swing.BoxLayout.Y_AXIS));

        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPrecioCompra.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPrecioVenta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStock.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPrecioCompra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPrecio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtStock.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        panelIzquierdo.add(lblNombre);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtNombre);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblPrecioCompra);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtPrecioCompra);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblPrecioVenta);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtPrecio);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblStock);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtStock);
        panelIzquierdo.add(space(22));

        panelAcciones.setOpaque(false);

        configurarBoton(btnGuardar, new Color(33, 150, 243));
        configurarBoton(btnActualizar, new Color(46, 125, 50));
        configurarBoton(btnEliminar, new Color(198, 40, 40));
        configurarBoton(btnEntrada, new Color(0, 121, 107));
        configurarBoton(btnSalida, new Color(123, 31, 162));

        btnGuardar.addActionListener(evt -> btnGuardarActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnEliminar.addActionListener(evt -> btnEliminarActionPerformed());
        btnEntrada.addActionListener(evt -> btnEntradaActionPerformed());
        btnSalida.addActionListener(evt -> btnSalidaActionPerformed());

        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnEntrada);
        panelAcciones.add(btnActualizar);
        panelAcciones.add(btnSalida);
        panelAcciones.add(btnEliminar);
        panelAcciones.add(new JLabel(""));

        panelIzquierdo.add(panelAcciones);

        panelDerecho.setBackground(new Color(240, 242, 245));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));

        tablaProductos.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"#", "ID", "Nombre", "Precio Compra", "Precio Venta", "Stock"}
        ) {
            Class[] types = new Class[]{
                Integer.class, Object.class, Object.class, Object.class, Object.class, Object.class
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        splitPane.setLeftComponent(panelIzquierdo);
        splitPane.setRightComponent(panelDerecho);
        splitPane.setResizeWeight(0.30);
        splitPane.setDividerLocation(380);
        splitPane.setBorder(null);

        panelContenido.add(splitPane, BorderLayout.CENTER);

        panelPrincipal.add(panelCabecera, BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        boton.setPreferredSize(new Dimension(150, 50));
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        boton.setOpaque(true);
    }

    private JComponent space(int height) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(1, height));
        return p;
    }

    private void configurarTabla() {
        tablaProductos.getTableHeader().setReorderingAllowed(false);
        tablaProductos.getTableHeader().setResizingAllowed(false);
        tablaProductos.setRowHeight(30);
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setSelectionBackground(new Color(0, 120, 215));
        tablaProductos.setSelectionForeground(Color.WHITE);
        tablaProductos.setGridColor(new Color(215, 215, 215));
        tablaProductos.setShowGrid(true);
        tablaProductos.setFillsViewportHeight(true);

        tablaProductos.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaProductos.getColumnModel().getColumn(1).setMinWidth(0);
        tablaProductos.getColumnModel().getColumn(1).setMaxWidth(0);
        tablaProductos.getColumnModel().getColumn(1).setWidth(0);
        tablaProductos.getColumnModel().getColumn(2).setPreferredWidth(240);
        tablaProductos.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaProductos.getColumnModel().getColumn(4).setPreferredWidth(120);
        tablaProductos.getColumnModel().getColumn(5).setPreferredWidth(90);

        tablaProductos.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (value != null) {
                    try {
                        int stock = Integer.parseInt(value.toString());

                        if (stock < 10) {
                            c.setBackground(new Color(255, 150, 150));
                        } else if (stock <= 19) {
                            c.setBackground(new Color(255, 230, 150));
                        } else {
                            c.setBackground(new Color(170, 240, 170));
                        }

                        c.setForeground(Color.BLACK);
                    } catch (NumberFormatException e) {
                        c.setBackground(table.getBackground());
                        c.setForeground(table.getForeground());
                    }
                }

                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }

                return c;
            }
        });

        tablaProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tablaProductos.getSelectedRow();
                if (fila != -1) {
                    txtNombre.setText(tablaProductos.getValueAt(fila, 2).toString());
                    txtPrecioCompra.setText(tablaProductos.getValueAt(fila, 3).toString());
                    txtPrecio.setText(tablaProductos.getValueAt(fila, 4).toString());
                    txtStock.setText(tablaProductos.getValueAt(fila, 5).toString());
                }
            }
        });
    }

    private void configurarBuscador() {
        popup = new JPopupMenu();
        popup.setFocusable(false);

        listaSugerencias = new JList<>();
        listaSugerencias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaSugerencias.setFixedCellHeight(28);
        listaSugerencias.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        listaSugerencias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String seleccionado = listaSugerencias.getSelectedValue();
                if (seleccionado != null) {
                    txtBuscar.setText(seleccionado);
                    popup.setVisible(false);
                    buscarProductos(seleccionado);
                }
            }
        });

        popup.add(new JScrollPane(listaSugerencias));
    }

    public void cargarProductos() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();
            String sql = "SELECT * FROM productos ORDER BY nombre ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                    new Object[]{"#", "ID", "Nombre", "Precio Compra", "Precio Venta", "Stock"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            int contador = 1;

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    contador++,
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio"),
                    rs.getInt("stock")
                });
            }

            tablaProductos.setModel(modelo);
            configurarTabla();
            verificarAlertasReorden();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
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

    private boolean validarCampos() {
        if (txtNombre.getText().trim().isEmpty()
                || txtPrecioCompra.getText().trim().isEmpty()
                || txtPrecio.getText().trim().isEmpty()
                || txtStock.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos");
            return false;
        }

        try {
            double precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            double precioVenta = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            if (precioCompra < 0 || precioVenta < 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Los valores no pueden ser negativos");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Precio o stock inválido");
            return false;
        }

        return true;
    }

    private void buscarProductos(String texto) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();
            String sql = "SELECT * FROM productos WHERE nombre LIKE ? ORDER BY nombre ASC";
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + texto + "%");
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                    new Object[]{"#", "ID", "Nombre", "Precio Compra", "Precio Venta", "Stock"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            int contador = 1;

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    contador++,
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio"),
                    rs.getInt("stock")
                });
            }

            tablaProductos.setModel(modelo);
            configurarTabla();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al buscar productos: " + e.getMessage());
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

    private void mostrarSugerencias(String texto) {
        indiceSeleccion = 0;

        if (texto.length() < 2) {
            popup.setVisible(false);
            return;
        }

        DefaultListModel<String> modelo = new DefaultListModel<>();

        try (Connection conn = Conexion.conectar()) {
            String sql = "SELECT nombre FROM productos WHERE nombre LIKE ? ORDER BY nombre ASC LIMIT 5";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, texto + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelo.addElement(rs.getString("nombre"));
            }

            listaSugerencias.setModel(modelo);

            if (modelo.getSize() > 0) {
                popup.setLocation(
                        txtBuscar.getLocationOnScreen().x,
                        txtBuscar.getLocationOnScreen().y + txtBuscar.getHeight()
                );
                popup.setVisible(true);
                listaSugerencias.setSelectedIndex(0);
            } else {
                popup.setVisible(false);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void verificarAlertasReorden() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql = "SELECT id, stock FROM productos WHERE stock <= 10";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                int idProducto = rs.getInt("id");
                int stockActual = rs.getInt("stock");

                String check = "SELECT COUNT(*) FROM alertas_reorden WHERE id_producto = ? AND estado = 'PENDIENTE'";
                try (PreparedStatement psCheck = conn.prepareStatement(check)) {
                    psCheck.setInt(1, idProducto);
                    try (ResultSet rsCheck = psCheck.executeQuery()) {
                        if (rsCheck.next() && rsCheck.getInt(1) == 0) {
                            String insert = "INSERT INTO alertas_reorden(id_producto, stock_minimo, stock_actual, fecha_generada, estado) "
                                    + "VALUES (?, ?, ?, NOW(), 'PENDIENTE')";
                            try (PreparedStatement psInsert = conn.prepareStatement(insert)) {
                                psInsert.setInt(1, idProducto);
                                psInsert.setInt(2, 10);
                                psInsert.setInt(3, stockActual);
                                psInsert.executeUpdate();
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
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

    private void registrarEntradaInventario() {
        String idTexto = JOptionPane.showInputDialog(this, "Ingrese el ID del producto:");
        if (idTexto == null || idTexto.trim().isEmpty()) return;

        String codigoLote = JOptionPane.showInputDialog(this, "Código del lote:");
        if (codigoLote == null || codigoLote.trim().isEmpty()) return;

        String fechaVencimiento = JOptionPane.showInputDialog(this, "Fecha de vencimiento (YYYY-MM-DD) o deje vacío:");
        String cantidadTexto = JOptionPane.showInputDialog(this, "Cantidad de entrada:");
        String costoTexto = JOptionPane.showInputDialog(this, "Costo unitario de compra:");
        String observacion = JOptionPane.showInputDialog(this, "Observación (opcional):");
        if (observacion == null) observacion = "";

        try {
            int idProducto = Integer.parseInt(idTexto.trim());
            int cantidad = Integer.parseInt(cantidadTexto.trim());
            double costoUnitario = Double.parseDouble(costoTexto.trim());

            LoteService service = new LoteService();
            service.registrarEntradaConLote(
                    idProducto,
                    codigoLote.trim(),
                    fechaVencimiento,
                    cantidad,
                    costoUnitario,
                    "sistema",
                    observacion
            );

            JOptionPane.showMessageDialog(this, "Entrada registrada correctamente");
            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al registrar entrada: " + e.getMessage());
        }
    }

    private void registrarSalidaInventario() {
        String idTexto = JOptionPane.showInputDialog(this, "Ingrese el ID del producto:");
        if (idTexto == null || idTexto.trim().isEmpty()) return;

        String cantidadTexto = JOptionPane.showInputDialog(this, "Cantidad de salida:");
        String observacion = JOptionPane.showInputDialog(this, "Observación (opcional):");
        if (observacion == null) observacion = "";

        try {
            int idProducto = Integer.parseInt(idTexto.trim());
            int cantidad = Integer.parseInt(cantidadTexto.trim());

            LoteService service = new LoteService();
            service.registrarSalidaManualPEPS(idProducto, cantidad, "sistema", observacion);

            JOptionPane.showMessageDialog(this, "Salida registrada correctamente");
            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al registrar salida: " + e.getMessage());
        }
    }

    private void btnGuardarActionPerformed() {
        if (!validarCampos()) return;

        try {
            String nombre = txtNombre.getText().trim();
            double precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            double precioVenta = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            ProductoService ps = new ProductoService();
            ps.insertar(nombre, precioCompra, precioVenta, stock);

            JOptionPane.showMessageDialog(this, "Producto guardado correctamente");
            cargarProductos();

            txtNombre.setText("");
            txtPrecioCompra.setText("");
            txtPrecio.setText("");
            txtStock.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Precio o stock inválido");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void btnActualizarActionPerformed() {
        if (tablaProductos.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        if (!validarCampos()) return;

        try {
            int fila = tablaProductos.getSelectedRow();
            int id = Integer.parseInt(tablaProductos.getValueAt(fila, 1).toString());

            String nombre = txtNombre.getText().trim();
            double precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            double precioVenta = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            ProductoService ps = new ProductoService();
            ps.actualizar(id, nombre, precioCompra, precioVenta, stock);

            JOptionPane.showMessageDialog(this, "Producto actualizado correctamente");

            txtNombre.setText("");
            txtPrecioCompra.setText("");
            txtPrecio.setText("");
            txtStock.setText("");

            cargarProductos();
            tablaProductos.clearSelection();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void btnEliminarActionPerformed() {
        if (tablaProductos.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        int fila = tablaProductos.getSelectedRow();
        int id = Integer.parseInt(tablaProductos.getValueAt(fila, 1).toString());

        int opcion = JOptionPane.showConfirmDialog(this, "¿Eliminar producto?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) return;

        ProductoService ps = new ProductoService();
        ps.eliminar(id);

        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        cargarProductos();
        configurarTabla();
    }

    private void btnEntradaActionPerformed() {
        registrarEntradaInventario();
    }

    private void btnSalidaActionPerformed() {
        registrarSalidaInventario();
    }

    private void btnVolverActionPerformed() {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    private void txtBuscarActionPerformed() {
    }

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {
        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            cargarProductos();
            configurarTabla();
            popup.setVisible(false);
            return;
        }

        if (texto.length() >= 2) {
            mostrarSugerencias(texto);
        } else {
            popup.setVisible(false);
        }
    }

    private void txtBuscarKeyPressed(java.awt.event.KeyEvent evt) {
        int size = listaSugerencias.getModel().getSize();
        if (size == 0) return;

        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DOWN) {
            if (!popup.isVisible()) return;
            indiceSeleccion++;
            if (indiceSeleccion >= size) indiceSeleccion = 0;
            listaSugerencias.setSelectedIndex(indiceSeleccion);
            listaSugerencias.ensureIndexIsVisible(indiceSeleccion);
        }

        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_UP) {
            if (!popup.isVisible()) return;
            indiceSeleccion--;
            if (indiceSeleccion < 0) indiceSeleccion = size - 1;
            listaSugerencias.setSelectedIndex(indiceSeleccion);
            listaSugerencias.ensureIndexIsVisible(indiceSeleccion);
        }

        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            if (popup.isVisible() && indiceSeleccion >= 0) {
                String seleccionado = listaSugerencias.getSelectedValue();
                txtBuscar.setText(seleccionado);
                popup.setVisible(false);
                buscarProductos(seleccionado);
            } else {
                buscarProductos(txtBuscar.getText().trim());
            }
        }

        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
            popup.setVisible(false);
            indiceSeleccion = -1;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventarioView().setVisible(true));
    }

}