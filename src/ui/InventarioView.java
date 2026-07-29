package ui;

import java.awt.Cursor;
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
import javax.swing.Box;
import javax.swing.BoxLayout;
import ui.CustomUIComponents.RoundedPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import services.LoteService;
import services.ProductoService;

public class InventarioView extends JFrame {

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    private JPopupMenu popup;
    private JList<String> listaSugerencias;
    private int indiceSeleccion = 0;

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;

    private JTextField txtBuscar;
    private JTextField txtNombre;
    private JTextField txtPrecioCompra;
    private JTextField txtPrecio;
    private JTextField txtStock;

    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;

    private JTable tablaProductos;
    private JScrollPane scrollTabla;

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
        setLocationRelativeTo(null);
    }

    private void navigate(JFrame view) {
        view.setLocationRelativeTo(null);
        view.setVisible(true);
        this.dispose();
    }

    private void logout() {
        int resp = JOptionPane.showConfirmDialog(this, "¿Seguro que desea cerrar sesión?", "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            this.dispose();
            LoginView login = new LoginView();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        }
    }

    private JButton createSidebarButton(String text, IconDrawer.IconType iconType, boolean active, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setIcon(IconDrawer.getIcon(iconType, 18, 18, active ? Color.WHITE : COLOR_TEXT_DARK));
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
        btn.setForeground(active ? Color.WHITE : COLOR_TEXT_DARK);
        btn.setBackground(active ? COLOR_PRIMARY_DARK : COLOR_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(active);
        btn.setOpaque(active);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (action != null) {
            btn.addActionListener(action);
        }
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if(!active) {
                    btn.setBackground(new Color(245, 245, 245));
                    btn.setContentAreaFilled(true);
                    btn.setOpaque(true);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if(!active) {
                    btn.setContentAreaFilled(false);
                    btn.setOpaque(false);
                }
            }
        });

        return btn;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);

        // --- SIDEBAR ---
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(COLOR_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(220, getHeight()));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblBrand = new JLabel("SIICOR");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblBrand.setForeground(COLOR_PRIMARY_DARK);
        lblBrand.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        
        sidebarPanel.add(lblBrand);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JLabel lblMenu = new JLabel("MENU");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMenu.setForeground(COLOR_TEXT_MUTED);
        lblMenu.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        sidebarPanel.add(lblMenu);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        sidebarPanel.add(createSidebarButton("Dashboard", IconDrawer.IconType.DASHBOARD, false, e -> navigate(new MenuPrincipalView())));
        sidebarPanel.add(createSidebarButton("Inventario", IconDrawer.IconType.INVENTARIO, true, null));
        sidebarPanel.add(createSidebarButton("Ventas", IconDrawer.IconType.VENTAS, false, e -> navigate(new VentasView())));
        
        String rol = util.Session.getRolLogueado();
        
        if ("ADMINISTRADOR".equalsIgnoreCase(rol)) {
            sidebarPanel.add(createSidebarButton("Usuarios", IconDrawer.IconType.USUARIOS, false, e -> navigate(new UsuariosView())));
        }
        
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JLabel lblTools = new JLabel("HERRAMIENTAS");
        lblTools.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTools.setForeground(COLOR_TEXT_MUTED);
        lblTools.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        sidebarPanel.add(lblTools);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        if (!"OPERADOR".equalsIgnoreCase(rol)) {
            sidebarPanel.add(createSidebarButton("Reportes", IconDrawer.IconType.REPORTES, false, e -> navigate(new ReportesView())));
        }
        sidebarPanel.add(createSidebarButton("Fallas", IconDrawer.IconType.FALLAS, false, e -> navigate(new FallasView())));

        int alertasCount = 0;
        try {
            services.AlertaReordenService alertaService = new services.AlertaReordenService();
            alertasCount = alertaService.obtenerCantidadAlertasPendientes();
        } catch (Exception e) {}
        String alertasText = alertasCount > 0 ? "Alertas (" + alertasCount + ")" : "Alertas";

        if (!"OPERADOR".equalsIgnoreCase(rol)) {
            sidebarPanel.add(createSidebarButton(alertasText, IconDrawer.IconType.ALERTAS, false, e -> navigate(new AlertasView())));
            sidebarPanel.add(createSidebarButton("Auditoría", IconDrawer.IconType.AUDITORIA, false, e -> navigate(new AuditoriaView())));
        }

        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(createSidebarButton("Cerrar Sesión", IconDrawer.IconType.LOGOUT, false, e -> logout()));

        add(sidebarPanel, BorderLayout.WEST);

        // --- MAIN CONTENT ---
        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BorderLayout(20, 20));
        mainContentPanel.setBackground(COLOR_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // HEADER
        topHeaderPanel = new JPanel(new BorderLayout());
        topHeaderPanel.setOpaque(false);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Inventario");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
        String fechaHoy = java.time.LocalDate.now().format(dtf);
        JLabel lblDate = new JLabel(fechaHoy.substring(0, 1).toUpperCase() + fechaHoy.substring(1));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(COLOR_TEXT_MUTED);
        titlePanel.add(lblTitle);
        titlePanel.add(lblDate);

        JPanel userPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        String usrName = util.Session.getUsuarioLogueado();
        JLabel lblUser = new JLabel(usrName.substring(0, 1).toUpperCase() + usrName.substring(1).toLowerCase(), IconDrawer.getIcon(IconDrawer.IconType.USUARIOS, 16, 16, COLOR_TEXT_DARK), SwingConstants.RIGHT);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(COLOR_TEXT_DARK);
        userPanel.add(lblUser);

        topHeaderPanel.add(titlePanel, BorderLayout.WEST);
        topHeaderPanel.add(userPanel, BorderLayout.EAST);

        // CONTENIDO PRINCIPAL (Formulario arriba, tabla abajo, botones en footer)
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setOpaque(false);

        // 1. Form Card
        RoundedPanel formCard = new RoundedPanel(20, Color.WHITE);
        formCard.setLayout(new java.awt.GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.insets = new java.awt.Insets(10, 10, 10, 10);
        g.weightx = 1.0;

        // Fila 1
        txtNombre = createStyledTextField();
        g.gridx = 0; g.gridy = 0; formCard.add(createFieldWrapper("NOMBRE PRODUCTO", txtNombre), g);
        
        txtPrecioCompra = createStyledTextField();
        g.gridx = 1; g.gridy = 0; formCard.add(createFieldWrapper("PRECIO COMPRA", txtPrecioCompra), g);
        
        // Fila 2
        txtPrecio = createStyledTextField();
        g.gridx = 0; g.gridy = 1; formCard.add(createFieldWrapper("PRECIO VENTA", txtPrecio), g);
        
        txtStock = createStyledTextField();
        g.gridx = 1; g.gridy = 1; formCard.add(createFieldWrapper("STOCK", txtStock), g);

        // Fila 3: Buscador alineado a la derecha
        txtBuscar = createStyledTextField();
        txtBuscar.setToolTipText("Buscar producto...");
        txtBuscar.addActionListener(evt -> txtBuscarActionPerformed());
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) { txtBuscarKeyPressed(evt); }
            public void keyReleased(java.awt.event.KeyEvent evt) { txtBuscarKeyReleased(evt); }
        });
        JPanel searchWrapper = createFieldWrapper("BUSCAR / FILTRAR", txtBuscar);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.fill = java.awt.GridBagConstraints.NONE; g.anchor = java.awt.GridBagConstraints.EAST;
        searchWrapper.setPreferredSize(new Dimension(300, 60));
        formCard.add(searchWrapper, g);

        centerWrapper.add(formCard, BorderLayout.NORTH);

        // 2. Table Card
        RoundedPanel tableCard = new RoundedPanel(20, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        tablaProductos = new JTable();
        tablaProductos.setModel(new javax.swing.table.DefaultTableModel(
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
        scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollTabla, BorderLayout.CENTER);

        centerWrapper.add(tableCard, BorderLayout.CENTER);

        // 3. Botones Card (Footer)
        JPanel footerButtons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 0));
        footerButtons.setOpaque(false);

        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");

        configurarBoton(btnGuardar, COLOR_PRIMARY_DARK);
        configurarBoton(btnActualizar, COLOR_PRIMARY_DARK);
        configurarBoton(btnEliminar, COLOR_PRIMARY_DARK);

        btnEliminar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnEliminar.setBackground(new Color(198, 40, 40));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnEliminar.setBackground(COLOR_PRIMARY_DARK);
            }
        });

        btnGuardar.addActionListener(evt -> btnGuardarActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnEliminar.addActionListener(evt -> btnEliminarActionPerformed());

        footerButtons.add(btnGuardar);
        footerButtons.add(btnActualizar);
        footerButtons.add(btnEliminar);

        if ("OPERADOR".equalsIgnoreCase(util.Session.getRolLogueado())) {
            btnGuardar.setVisible(false);
            btnActualizar.setVisible(false);
            btnEliminar.setVisible(false);
            txtNombre.setEditable(false);
            txtPrecioCompra.setEditable(false);
            txtPrecio.setEditable(false);
            txtStock.setEditable(false);
        }

        centerWrapper.add(footerButtons, BorderLayout.SOUTH);

        mainContentPanel.add(topHeaderPanel, BorderLayout.NORTH);
        mainContentPanel.add(centerWrapper, BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createFieldWrapper(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXT_DARK);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return tf;
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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
                    util.Session.getUsuarioLogueado(),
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
            service.registrarSalidaManualPEPS(idProducto, cantidad, util.Session.getUsuarioLogueado(), observacion);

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