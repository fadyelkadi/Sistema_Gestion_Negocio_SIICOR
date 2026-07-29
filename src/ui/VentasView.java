package ui;

import database.Conexion;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import services.LoteService;
import services.FallaService;
import ui.CustomUIComponents.RoundedPanel;
import ui.CustomUIComponents.BarChartPanel;
import ui.CustomUIComponents.PieChartPanel;
import ui.IconDrawer;

public class VentasView extends JFrame {

    private JPanel mainContentPanel;
    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;
    private JPanel chartsPanel;

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43);
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    public VentasView() {
        initComponents();
        cargarHistorialVentas();
        cargarGraficos();
    }

    private void initComponents() {
        setTitle("SIICOR - Ventas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1250, 760));
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(COLOR_BG);

        // SIDEBAR
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(COLOR_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblLogo = new JLabel("SIICOR");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(COLOR_PRIMARY_DARK);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarPanel.add(lblLogo);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel lblMenu = new JLabel("MENU");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMenu.setForeground(COLOR_TEXT_MUTED);
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(lblMenu);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        sidebarPanel.add(createSidebarButton("Dashboard", IconDrawer.IconType.DASHBOARD, false, e -> navigate(new MenuPrincipalView())));
        sidebarPanel.add(createSidebarButton("Inventario", IconDrawer.IconType.INVENTARIO, false, e -> navigate(new InventarioView())));
        sidebarPanel.add(createSidebarButton("Ventas", IconDrawer.IconType.VENTAS, true, null));
        
        String rol = util.Session.getRolLogueado();
        
        if ("ADMINISTRADOR".equalsIgnoreCase(rol)) {
            sidebarPanel.add(createSidebarButton("Usuarios", IconDrawer.IconType.USUARIOS, false, e -> navigate(new UsuariosView())));
        }
        
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JLabel lblTools = new JLabel("HERRAMIENTAS");
        lblTools.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTools.setForeground(COLOR_TEXT_MUTED);
        lblTools.setAlignmentX(Component.LEFT_ALIGNMENT);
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
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // MAIN CONTENT
        mainContentPanel = new JPanel(new BorderLayout(0, 20));
        mainContentPanel.setBackground(COLOR_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // HEADER
        JPanel topHeaderPanel = new JPanel(new BorderLayout());
        topHeaderPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Órdenes y Ventas");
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

        // BODY
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setOpaque(false);

        // CHARTS
        chartsPanel = new JPanel(new BorderLayout(20, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setPreferredSize(new Dimension(0, 350));
        centerWrapper.add(chartsPanel, BorderLayout.NORTH);

        // HISTORY CARD
        RoundedPanel historyCard = new RoundedPanel(20, Color.WHITE);
        historyCard.setLayout(new BorderLayout());
        historyCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel historyHeader = new JPanel(new BorderLayout());
        historyHeader.setOpaque(false);
        JLabel lblHistoryTitle = new JLabel("Historial de Órdenes");
        lblHistoryTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        historyHeader.add(lblHistoryTitle, BorderLayout.WEST);

        JButton btnNuevaVenta = new JButton("+ Nueva Venta");
        btnNuevaVenta.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNuevaVenta.setForeground(Color.WHITE);
        btnNuevaVenta.setBackground(COLOR_PRIMARY_DARK);
        btnNuevaVenta.setFocusPainted(false);
        btnNuevaVenta.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnNuevaVenta.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevaVenta.addActionListener(e -> abrirNuevaVenta());
        
        if (!"OPERADOR".equalsIgnoreCase(util.Session.getRolLogueado())) {
            historyHeader.add(btnNuevaVenta, BorderLayout.EAST);
        }

        historyCard.add(historyHeader, BorderLayout.NORTH);

        tablaHistorial = new JTable();
        modeloHistorial = new DefaultTableModel(new Object[]{"Nº Venta", "Fecha", "Total Generado", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHistorial.setModel(modeloHistorial);
        tablaHistorial.setRowHeight(40);
        tablaHistorial.setShowGrid(false);
        tablaHistorial.setIntercellSpacing(new Dimension(0, 0));
        tablaHistorial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaHistorial.getTableHeader().setBackground(new Color(240, 245, 250));
        tablaHistorial.getTableHeader().setForeground(COLOR_TEXT_DARK);
        tablaHistorial.getTableHeader().setPreferredSize(new Dimension(0, 40));

        tablaHistorial.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                }
                if (column == 3) {
                    c.setForeground(new Color(46, 125, 50));
                    ((JLabel)c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    c.setForeground(COLOR_TEXT_DARK);
                }
                if (isSelected) {
                    c.setBackground(new Color(245, 245, 245));
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaHistorial);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        
        historyCard.add(scrollTabla, BorderLayout.CENTER);

        centerWrapper.add(historyCard, BorderLayout.CENTER);

        mainContentPanel.add(topHeaderPanel, BorderLayout.NORTH);
        mainContentPanel.add(centerWrapper, BorderLayout.CENTER);

        panelPrincipal.add(sidebarPanel, BorderLayout.WEST);

        JScrollPane scrollMain = new JScrollPane(mainContentPanel);
        scrollMain.setBorder(BorderFactory.createEmptyBorder());
        scrollMain.getVerticalScrollBar().setUnitIncrement(16);
        panelPrincipal.add(scrollMain, BorderLayout.CENTER);

        setContentPane(panelPrincipal);
    }

    private void cargarGraficos() {
        chartsPanel.removeAll();

        // 1. Bar Chart
        List<Double> barData = new ArrayList<>();
        List<String> barLabels = new ArrayList<>();
        
        try (Connection conn = Conexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DATE_FORMAT(fecha, '%b') as mes, SUM(total) as suma FROM ventas GROUP BY MONTH(fecha) LIMIT 6")) {
            
            while(rs.next()) {
                barLabels.add(rs.getString("mes"));
                barData.add(rs.getDouble("suma"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (barData.isEmpty()) {
            barData.addAll(List.of(150.0, 300.0, 200.0, 450.0, 350.0));
            barLabels.addAll(List.of("Ene", "Feb", "Mar", "Abr", "May"));
        }

        RoundedPanel barChartContainer = new RoundedPanel(20, Color.WHITE);
        barChartContainer.setLayout(new BorderLayout(10, 10));
        barChartContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel lblBarTitle = new JLabel("Rendimiento de Ventas");
        lblBarTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        barChartContainer.add(lblBarTitle, BorderLayout.NORTH);
        int[] barDataArray = barData.stream().mapToInt(Double::intValue).toArray();
        String[] barLabelsArray = barLabels.toArray(new String[0]);
        barChartContainer.add(new BarChartPanel(barDataArray, barLabelsArray, new Color(13, 71, 43)), BorderLayout.CENTER);

        // 2. Pie Chart
        List<Double> pieData = new ArrayList<>();
        List<String> pieLabels = new ArrayList<>();
        List<Color> pieColors = new ArrayList<>();
        Color[] predefinedColors = {
            new Color(255, 99, 132), new Color(54, 162, 235), 
            new Color(255, 206, 86), new Color(75, 192, 192), 
            new Color(153, 102, 255), new Color(255, 159, 64)
        };
        
        try (Connection conn = Conexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT p.nombre, SUM(d.cantidad) as cant FROM detalle_venta d JOIN productos p ON d.id_producto = p.id GROUP BY p.id ORDER BY cant DESC")) {
            
            List<String> tempLabels = new ArrayList<>();
            List<Double> tempCants = new ArrayList<>();
            double totalCant = 0;
            
            while(rs.next()) {
                tempLabels.add(rs.getString("nombre"));
                double cant = rs.getDouble("cant");
                tempCants.add(cant);
                totalCant += cant;
            }
            
            double otrosCant = 0;
            int colorIndex = 0;
            
            for (int i = 0; i < tempCants.size(); i++) {
                double porc = tempCants.get(i) / totalCant;
                if (porc >= 0.15) {
                    pieLabels.add(tempLabels.get(i));
                    pieData.add(tempCants.get(i));
                    pieColors.add(predefinedColors[colorIndex % predefinedColors.length]);
                    colorIndex++;
                } else {
                    otrosCant += tempCants.get(i);
                }
            }
            
            if (otrosCant > 0) {
                pieLabels.add("Otros");
                pieData.add(otrosCant);
                pieColors.add(new Color(160, 160, 160)); // Gris
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (pieData.isEmpty()) {
            pieData.addAll(List.of(40.0, 30.0, 20.0, 10.0));
            pieLabels.addAll(List.of("Prod A", "Prod B", "Prod C", "Prod D"));
        }

        RoundedPanel pieChartContainer = new RoundedPanel(20, COLOR_PRIMARY_DARK); 
        pieChartContainer.setLayout(new BorderLayout(10, 10));
        pieChartContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pieChartContainer.setPreferredSize(new Dimension(300, 0));
        JLabel lblPieTitle = new JLabel("Top Productos");
        lblPieTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPieTitle.setForeground(Color.WHITE);
        pieChartContainer.add(lblPieTitle, BorderLayout.NORTH);
        double[] pieDataArray = pieData.stream().mapToDouble(Double::doubleValue).toArray();
        String[] pieLabelsArray = pieLabels.toArray(new String[0]);
        Color[] pieColorsArray = pieColors.toArray(new Color[0]);
        pieChartContainer.add(new PieChartPanel(pieDataArray, pieLabelsArray, pieColorsArray), BorderLayout.CENTER);

        chartsPanel.add(barChartContainer, BorderLayout.CENTER);
        chartsPanel.add(pieChartContainer, BorderLayout.EAST);
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }

    private void cargarHistorialVentas() {
        modeloHistorial.setRowCount(0);
        try (Connection conn = Conexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, fecha, total FROM ventas ORDER BY id DESC LIMIT 50")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String fecha = rs.getString("fecha");
                double total = rs.getDouble("total");
                modeloHistorial.addRow(new Object[]{id, fecha, String.format("$%.2f", total), "Completada"});
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirNuevaVenta() {
        NuevaVentaDialog dialog = new NuevaVentaDialog(this);
        dialog.setVisible(true);
        cargarHistorialVentas();
        cargarGraficos();
    }

    private JButton createSidebarButton(String text, IconDrawer.IconType iconType, boolean active, ActionListener action) {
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

    private void navigate(JFrame view) {
        view.setLocationRelativeTo(null);
        view.setVisible(true);
        this.dispose();
    }

    private void logout() {
        new LoginView().setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentasView().setVisible(true));
    }

    // =========================================================================
    // INNER CLASS PARA EL CARRITO DE VENTAS
    // =========================================================================
    private class NuevaVentaDialog extends JDialog {
        private JComboBox<String> cbProductos;
        private JTextField txtCantidad;
        private JButton btnAgregar;
        private JButton btnQuitar;
        private JButton btnVender;
        private JLabel lblTotal;
        private JTable tablaVenta;

        public NuevaVentaDialog(JFrame parent) {
            super(parent, "Nueva Venta (Punto de Venta)", true);
            setSize(900, 600);
            setLocationRelativeTo(parent);
            initComponents();
            cargarProductos();
        }

        private void initComponents() {
            JPanel panelContenido = new JPanel(new BorderLayout(20, 20));
            panelContenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            panelContenido.setBackground(COLOR_BG);

            // Panel Izquierdo (Controles)
            JPanel panelIzquierdo = new JPanel();
            panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
            panelIzquierdo.setBackground(COLOR_BG);
            panelIzquierdo.setPreferredSize(new Dimension(280, 0));

            JLabel lblProducto = new JLabel("PRODUCTO");
            lblProducto.setFont(new Font("Segoe UI", Font.BOLD, 13));
            cbProductos = new JComboBox<>();
            cbProductos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            cbProductos.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            JLabel lblCantidad = new JLabel("CANTIDAD");
            lblCantidad.setFont(new Font("Segoe UI", Font.BOLD, 13));
            txtCantidad = new JTextField();
            txtCantidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            txtCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            lblTotal = new JLabel("Total: 0.00");
            lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));

            JPanel panelBotones = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
            panelBotones.setOpaque(false);
            panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // Forzar 20px de margen inferior
            
            btnAgregar = new JButton("Agregar");
            btnAgregar.setBackground(new Color(0, 181, 75)); // Verde corporativo vibrante
            btnAgregar.setForeground(Color.WHITE);
            btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnAgregar.setFocusPainted(false);
            btnAgregar.setBorderPainted(false);
            btnAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            btnQuitar = new JButton("Quitar");
            btnQuitar.setBackground(new Color(220, 53, 69)); // Rojo sutil
            btnQuitar.setForeground(Color.WHITE);
            btnQuitar.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btnQuitar.setFocusPainted(false);
            btnQuitar.setBorderPainted(false);
            btnQuitar.setCursor(new Cursor(Cursor.HAND_CURSOR));

            panelBotones.add(btnAgregar);
            panelBotones.add(btnQuitar);

            RoundedPanel panelTotal = new RoundedPanel(15, COLOR_PRIMARY_DARK);
            panelTotal.setLayout(new BorderLayout());
            panelTotal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            lblTotal = new JLabel("Total: $0.00", SwingConstants.CENTER);
            lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblTotal.setForeground(Color.WHITE);
            panelTotal.add(lblTotal, BorderLayout.CENTER);

            btnVender = new JButton("Completar Venta");
            btnVender.setBackground(new Color(46, 125, 50));
            btnVender.setForeground(Color.WHITE);
            btnVender.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btnVender.setFocusPainted(false);
            btnVender.setBorderPainted(false);
            btnVender.setPreferredSize(new Dimension(0, 50));
            btnVender.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            btnVender.setCursor(new Cursor(Cursor.HAND_CURSOR));

            panelIzquierdo.add(lblProducto);
            panelIzquierdo.add(Box.createVerticalStrut(6));
            panelIzquierdo.add(cbProductos);
            panelIzquierdo.add(Box.createVerticalStrut(16));
            panelIzquierdo.add(lblCantidad);
            panelIzquierdo.add(Box.createVerticalStrut(6));
            panelIzquierdo.add(txtCantidad);
            panelIzquierdo.add(Box.createVerticalStrut(24));
            panelIzquierdo.add(panelBotones);
            panelIzquierdo.add(Box.createVerticalGlue()); // Empuja el contenido hacia abajo
            panelIzquierdo.add(Box.createVerticalStrut(20)); // Asegura al menos 20px de margen
            panelIzquierdo.add(panelTotal);
            panelIzquierdo.add(Box.createVerticalStrut(15));
            panelIzquierdo.add(btnVender);

            // Panel Derecho (Tabla)
            RoundedPanel panelDerecho = new RoundedPanel(15, Color.WHITE);
            panelDerecho.setLayout(new BorderLayout());
            panelDerecho.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

            tablaVenta = new JTable();
            tablaVenta.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Nombre", "Precio", "Cantidad", "Subtotal"}
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            });
            tablaVenta.setRowHeight(35);
            tablaVenta.setSelectionBackground(new Color(240, 245, 240));
            tablaVenta.setSelectionForeground(COLOR_TEXT_DARK);
            tablaVenta.setShowGrid(false);
            tablaVenta.setIntercellSpacing(new Dimension(0, 0));
            
            tablaVenta.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            tablaVenta.getTableHeader().setBackground(new Color(235, 240, 245));
            tablaVenta.getTableHeader().setForeground(COLOR_TEXT_DARK);
            tablaVenta.getTableHeader().setPreferredSize(new Dimension(0, 40));
            tablaVenta.getTableHeader().setBorder(BorderFactory.createEmptyBorder());

            tablaVenta.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    if (c instanceof JComponent) {
                        ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                    }
                    if (column == 4) {
                        c.setForeground(new Color(46, 125, 50));
                        ((JLabel)c).setFont(new Font("Segoe UI", Font.BOLD, 14));
                    } else {
                        c.setForeground(COLOR_TEXT_DARK);
                        ((JLabel)c).setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    }
                    if (isSelected) {
                        c.setBackground(new Color(245, 250, 245));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                    return c;
                }
            });

            JScrollPane scrollTabla = new JScrollPane(tablaVenta);
            scrollTabla.setBorder(BorderFactory.createEmptyBorder());
            scrollTabla.getViewport().setBackground(Color.WHITE);
            panelDerecho.add(scrollTabla, BorderLayout.CENTER);

            panelContenido.add(panelIzquierdo, BorderLayout.WEST);
            panelContenido.add(panelDerecho, BorderLayout.CENTER);
            setContentPane(panelContenido);

            // Listeners
            btnAgregar.addActionListener(e -> agregarAlCarrito());
            btnQuitar.addActionListener(e -> quitarDelCarrito());
            btnVender.addActionListener(e -> procesarVenta());
        }

        private void cargarProductos() {
            try (Connection conn = Conexion.conectar();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, nombre FROM productos ORDER BY nombre ASC")) {

                DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
                while (rs.next()) {
                    modelo.addElement(rs.getInt("id") + " - " + rs.getString("nombre"));
                }
                cbProductos.setModel(modelo);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void agregarAlCarrito() {
            if (cbProductos.getSelectedItem() == null) return;
            String txt = txtCantidad.getText().trim();
            if (txt.isEmpty()) return;

            int cantidad;
            try {
                cantidad = Integer.parseInt(txt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida");
                return;
            }

            if (cantidad <= 0) return;

            String item = cbProductos.getSelectedItem().toString();
            int id = Integer.parseInt(item.split(" - ")[0]);

            try (Connection conn = Conexion.conectar();
                 PreparedStatement ps = conn.prepareStatement("SELECT nombre, precio, stock FROM productos WHERE id = ?")) {
                 
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;

                    String nombre = rs.getString("nombre");
                    double precioVenta = rs.getDouble("precio");
                    int stock = rs.getInt("stock");

                    DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
                    boolean existe = false;

                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        if (Integer.parseInt(modelo.getValueAt(i, 0).toString()) == id) {
                            int cantidadActual = Integer.parseInt(modelo.getValueAt(i, 3).toString());
                            int nuevaCantidad = cantidadActual + cantidad;
                            if (nuevaCantidad > stock) {
                                JOptionPane.showMessageDialog(this, "Stock insuficiente");
                                FallaService.registrar("Stock insuficiente acumulado | ID: " + id + " | Intento: " + nuevaCantidad + " | Stock: " + stock);
                                return;
                            }
                            modelo.setValueAt(nuevaCantidad, i, 3);
                            modelo.setValueAt(precioVenta * nuevaCantidad, i, 4);
                            existe = true;
                            break;
                        }
                    }

                    if (!existe) {
                        if (cantidad > stock) {
                            JOptionPane.showMessageDialog(this, "Stock insuficiente");
                            FallaService.registrar("Stock insuficiente nuevo | ID: " + id + " | Cantidad: " + cantidad + " | Stock: " + stock);
                            return;
                        }
                        modelo.addRow(new Object[]{id, nombre, precioVenta, cantidad, precioVenta * cantidad});
                    }

                    calcularTotal();
                    txtCantidad.setText("");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void quitarDelCarrito() {
            int fila = tablaVenta.getSelectedRow();
            if (fila == -1) return;
            ((DefaultTableModel) tablaVenta.getModel()).removeRow(fila);
            calcularTotal();
        }

        private void calcularTotal() {
            double total = 0;
            DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
            for (int i = 0; i < modelo.getRowCount(); i++) {
                total += Double.parseDouble(modelo.getValueAt(i, 4).toString());
            }
            lblTotal.setText("Total: " + String.format("%.2f", total));
        }

        private void procesarVenta() {
            DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
            if (modelo.getRowCount() == 0) return;

            int opcion = JOptionPane.showConfirmDialog(this, "¿Confirmar venta?", "Venta", JOptionPane.YES_NO_OPTION);
            if (opcion != JOptionPane.YES_OPTION) return;

            Connection conn = null;
            try {
                conn = Conexion.conectar();
                conn.setAutoCommit(false);

                double total = 0;
                for (int i = 0; i < modelo.getRowCount(); i++) {
                    total += Double.parseDouble(modelo.getValueAt(i, 4).toString());
                }

                PreparedStatement psVenta = conn.prepareStatement("INSERT INTO ventas(fecha, total) VALUES (NOW(), ?)", Statement.RETURN_GENERATED_KEYS);
                psVenta.setDouble(1, total);
                psVenta.executeUpdate();

                ResultSet rsVenta = psVenta.getGeneratedKeys();
                if (!rsVenta.next()) throw new Exception("No se pudo obtener el ID de la venta");
                int idVenta = rsVenta.getInt(1);

                LoteService loteService = new LoteService();
                for (int i = 0; i < modelo.getRowCount(); i++) {
                    int idProducto = Integer.parseInt(modelo.getValueAt(i, 0).toString());
                    int cantidad = Integer.parseInt(modelo.getValueAt(i, 3).toString());
                    double precio = Double.parseDouble(modelo.getValueAt(i, 2).toString());
                    loteService.registrarVentaPEPS(conn, idVenta, idProducto, cantidad, precio, util.Session.getUsuarioLogueado());
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Venta realizada correctamente");
                
                StringBuilder sb = new StringBuilder();
                sb.append("=========== FACTURA ===========\n");
                sb.append("Fecha: ").append(java.time.LocalDateTime.now()).append("\n");
                sb.append("--------------------------------\n");
                for (int i = 0; i < modelo.getRowCount(); i++) {
                    sb.append(modelo.getValueAt(i, 1)).append(" x").append(modelo.getValueAt(i, 3))
                      .append(" = ").append(modelo.getValueAt(i, 4)).append("\n");
                }
                sb.append("TOTAL: ").append(total).append("\n");
                
                FacturaView f = new FacturaView(sb.toString());
                f.setLocationRelativeTo(null);
                f.setVisible(true);

                this.dispose();

            } catch (Exception e) {
                try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
                JOptionPane.showMessageDialog(this, "Error en la venta: " + e.getMessage());
                FallaService.registrar("VENTA FALLIDA → " + e.getMessage());
            } finally {
                try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (Exception e) {}
            }
        }
    }
}