package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import services.IndicadoresFinancierosService;
import services.IndicadoresFinancierosService.Indicadores;
import ui.CustomUIComponents.RoundedPanel;

public class ReportesView extends JFrame {

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;

    private JLabel lblVentas;
    private JLabel lblCostos;
    private JLabel lblUtilidad;
    private JLabel lblMargen;

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;

    private JButton btnBuscar;
    private JButton btnTop;
    private JButton btnActualizar;
    private JButton btnExportar;

    private JTable tablaReportes;

    public ReportesView() {
        initComponents();
        WindowConfig.configurarSecundaria(this);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        cargarReporteGeneral();
        cargarResumenGeneral();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        sidebarPanel.add(createSidebarButton("Inventario", IconDrawer.IconType.INVENTARIO, false, e -> navigate(new InventarioView())));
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
            sidebarPanel.add(createSidebarButton("Reportes", IconDrawer.IconType.REPORTES, true, null));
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
        JLabel lblTitle = new JLabel("Reportes");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        JLabel lblDate = new JLabel("Ventas, rentabilidad y productos más vendidos");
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

        // BODY CONTENT
        JPanel dashboardBody = new JPanel(new BorderLayout(0, 20));
        dashboardBody.setOpaque(false);

        // FILTERS AND CARDS (NORTH)
        JPanel topContentPanel = new JPanel(new BorderLayout(0, 20));
        topContentPanel.setOpaque(false);

        // FILTERS PANEL
        RoundedPanel panelFiltros = new RoundedPanel(20, Color.WHITE);
        panelFiltros.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelFiltros.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel lblFechaInicio = new JLabel("Desde:");
        lblFechaInicio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFechaInicio.setForeground(COLOR_TEXT_DARK);
        
        JLabel lblFechaFin = new JLabel("Hasta:");
        lblFechaFin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFechaFin.setForeground(COLOR_TEXT_DARK);

        txtFechaInicio = new JTextField();
        txtFechaInicio.setPreferredSize(new Dimension(140, 32));
        txtFechaInicio.setEditable(false);
        txtFechaInicio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        txtFechaInicio.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ui.CustomUIComponents.DatePicker dp = new ui.CustomUIComponents.DatePicker(ReportesView.this);
                String d = dp.setPickedDate();
                if (d != null && !d.isEmpty()) txtFechaInicio.setText(d);
            }
        });

        txtFechaFin = new JTextField();
        txtFechaFin.setPreferredSize(new Dimension(140, 32));
        txtFechaFin.setEditable(false);
        txtFechaFin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        txtFechaFin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ui.CustomUIComponents.DatePicker dp = new ui.CustomUIComponents.DatePicker(ReportesView.this);
                String d = dp.setPickedDate();
                if (d != null && !d.isEmpty()) txtFechaFin.setText(d);
            }
        });

        btnBuscar = new JButton("Buscar");
        btnTop = new JButton("Más Vendidos");
        btnActualizar = new JButton("Actualizar");
        btnExportar = new JButton("Exportar CSV");

        configurarBoton(btnBuscar, COLOR_PRIMARY_DARK);
        configurarBoton(btnTop, COLOR_PRIMARY_DARK);
        configurarBoton(btnActualizar, COLOR_PRIMARY_DARK);
        configurarBoton(btnExportar, COLOR_PRIMARY_DARK);

        btnBuscar.addActionListener(evt -> btnBuscarActionPerformed());
        btnTop.addActionListener(evt -> btnTopActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnExportar.addActionListener(evt -> btnExportarActionPerformed());

        panelFiltros.add(lblFechaInicio);
        panelFiltros.add(txtFechaInicio);
        panelFiltros.add(lblFechaFin);
        panelFiltros.add(txtFechaFin);
        panelFiltros.add(btnBuscar);
        panelFiltros.add(btnTop);
        panelFiltros.add(btnActualizar);
        panelFiltros.add(btnExportar);

        // METRICS CARDS PANEL
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(0, 120));

        lblVentas = new JLabel("0.00");
        lblCostos = new JLabel("0.00");
        lblUtilidad = new JLabel("0.00");
        lblMargen = new JLabel("0.00%");

        cardsPanel.add(createMetricCard("Ventas Totales", lblVentas, COLOR_PRIMARY_DARK, Color.WHITE, true, IconDrawer.IconType.MONEY));
        cardsPanel.add(createMetricCard("Costos Totales", lblCostos, Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.BOX));
        cardsPanel.add(createMetricCard("Utilidad", lblUtilidad, Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.MONEY));
        cardsPanel.add(createMetricCard("Margen", lblMargen, Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.INDICADORES));

        topContentPanel.add(panelFiltros, BorderLayout.NORTH);
        topContentPanel.add(cardsPanel, BorderLayout.CENTER);

        // TABLE PANEL (CENTER)
        RoundedPanel tableContainer = new RoundedPanel(20, Color.WHITE);
        tableContainer.setLayout(new BorderLayout(10, 10));
        tableContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTableTitle = new JLabel("Historial de Ventas");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTableTitle.setForeground(COLOR_PRIMARY_DARK);
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        tablaReportes = new JTable();
        tablaReportes.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Fecha", "Cantidad Ventas", "Total Vendido"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tablaReportes.setRowHeight(28);
        tablaReportes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaReportes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaReportes.getTableHeader().setBackground(new Color(245, 245, 245));
        tablaReportes.getTableHeader().setReorderingAllowed(false);
        tablaReportes.getTableHeader().setResizingAllowed(false);
        tablaReportes.setSelectionBackground(new Color(235, 245, 240));
        tablaReportes.setSelectionForeground(COLOR_TEXT_DARK);
        tablaReportes.setGridColor(new Color(235, 235, 235));
        tablaReportes.setShowGrid(true);

        JScrollPane scrollTabla = new JScrollPane(tablaReportes);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scrollTabla, BorderLayout.CENTER);

        dashboardBody.add(topContentPanel, BorderLayout.NORTH);
        dashboardBody.add(tableContainer, BorderLayout.CENTER);

        mainContentPanel.add(topHeaderPanel, BorderLayout.NORTH);
        mainContentPanel.add(dashboardBody, BorderLayout.CENTER);

        add(sidebarPanel, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);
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

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        boton.setOpaque(true);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private RoundedPanel createMetricCard(String title, JLabel lblValue, Color bgColor, Color fgColor, boolean invertedBadge, IconDrawer.IconType iconType) {
        RoundedPanel card = new RoundedPanel(20, bgColor);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        
        RoundedPanel iconPanel = new RoundedPanel(10, invertedBadge ? new Color(255,255,255,50) : new Color(235,235,235));
        iconPanel.setPreferredSize(new Dimension(40, 40));
        iconPanel.setMaximumSize(new Dimension(40, 40));
        iconPanel.setLayout(new BorderLayout());
        
        JLabel lblIcon = new JLabel();
        lblIcon.setIcon(IconDrawer.getIcon(iconType, 20, 20, fgColor));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        iconPanel.add(lblIcon, BorderLayout.CENTER);
        
        topRow.add(iconPanel, BorderLayout.WEST);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(fgColor == Color.WHITE ? new Color(220, 220, 220) : COLOR_TEXT_MUTED);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(fgColor);

        card.add(topRow);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblValue);

        return card;
    }

    private void cargarReporteGeneral() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql =
                "SELECT DATE(fecha) AS fecha, COUNT(*) AS cantidad, SUM(total) AS total " +
                "FROM ventas " +
                "GROUP BY DATE(fecha) " +
                "ORDER BY DATE(fecha) DESC";

            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Fecha", "Cantidad Ventas", "Total Vendido"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("fecha"),
                    rs.getInt("cantidad"),
                    rs.getDouble("total")
                });
            }

            tablaReportes.setModel(modelo);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar reporte general: " + e.getMessage());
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

    private void cargarVentasPorFecha(String inicio, String fin) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            if (!inicio.matches("\\d{4}-\\d{2}-\\d{2}") || !fin.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Formato inválido (YYYY-MM-DD)");
                return;
            }

            conn = Conexion.conectar();

            String sql =
                "SELECT id, fecha, total " +
                "FROM ventas " +
                "WHERE fecha BETWEEN ? AND ? " +
                "ORDER BY fecha DESC";

            ps = conn.prepareStatement(sql);
            ps.setString(1, inicio + " 00:00:00");
            ps.setString(2, fin + " 23:59:59");

            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"ID Venta", "Fecha", "Total Vendido"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("fecha"),
                    rs.getDouble("total")
                });
            }

            tablaReportes.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al filtrar ventas: " + e.getMessage());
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

    private void cargarResumenGeneral() {
        try {
            IndicadoresFinancierosService service = new IndicadoresFinancierosService();
            Indicadores ind = service.calcularIndicadoresTotales();

            lblVentas.setText(String.format("$%.2f", ind.totalVendido));
            lblCostos.setText(String.format("$%.2f", ind.totalCosto));
            lblUtilidad.setText(String.format("$%.2f", ind.utilidad));
            lblMargen.setText(String.format("%.2f%%", ind.margen));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar resumen: " + e.getMessage());
        }
    }

    private void cargarResumenPorFecha(String inicio, String fin) {
        try {
            IndicadoresFinancierosService service = new IndicadoresFinancierosService();
            Indicadores ind = service.calcularIndicadoresPorFecha(inicio, fin);

            lblVentas.setText(String.format("$%.2f", ind.totalVendido));
            lblCostos.setText(String.format("$%.2f", ind.totalCosto));
            lblUtilidad.setText(String.format("$%.2f", ind.utilidad));
            lblMargen.setText(String.format("%.2f%%", ind.margen));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar resumen por fecha: " + e.getMessage());
        }
    }

    private void topProductos() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql =
                "SELECT p.nombre, " +
                "SUM(d.cantidad) AS unidades_vendidas, " +
                "SUM(d.cantidad * d.precio_venta_unitario) AS total_vendido, " +
                "SUM(d.cantidad * d.precio_compra_unitario) AS total_costo, " +
                "SUM(d.cantidad * (d.precio_venta_unitario - d.precio_compra_unitario)) AS utilidad " +
                "FROM detalle_venta d " +
                "JOIN productos p ON p.id = d.id_producto " +
                "GROUP BY p.id, p.nombre " +
                "ORDER BY utilidad DESC";

            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            StringBuilder mensaje = new StringBuilder("TOP PRODUCTOS POR UTILIDAD:\n\n");
            boolean hayDatos = false;

            while (rs.next()) {
                hayDatos = true;
                mensaje.append(rs.getString("nombre"))
                       .append(" | Unidades: ")
                       .append(rs.getInt("unidades_vendidas"))
                       .append(" | Utilidad: $")
                       .append(String.format("%.2f", rs.getDouble("utilidad")))
                       .append("\n");
            }

            if (!hayDatos) {
                mensaje.append("No hay ventas registradas.");
            }

            JOptionPane.showMessageDialog(this, mensaje.toString());

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al consultar top productos: " + e.getMessage());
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

    private void btnBuscarActionPerformed() {
        String inicio = txtFechaInicio.getText().trim();
        String fin = txtFechaFin.getText().trim();

        if (inicio.isEmpty() || fin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese ambas fechas");
            return;
        }

        cargarVentasPorFecha(inicio, fin);
        cargarResumenPorFecha(inicio, fin);
    }

    private void btnTopActionPerformed() {
        topProductos();
    }

    private void btnActualizarActionPerformed() {
        txtFechaInicio.setText("");
        txtFechaFin.setText("");
        cargarReporteGeneral();
        cargarResumenGeneral();
    }

    private void btnExportarActionPerformed() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte CSV");

        int seleccion = chooser.showSaveDialog(this);
        if (seleccion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }

        try (FileWriter fw = new FileWriter(archivo)) {
            DefaultTableModel modelo = (DefaultTableModel) tablaReportes.getModel();

            for (int c = 0; c < modelo.getColumnCount(); c++) {
                fw.append(modelo.getColumnName(c));
                if (c < modelo.getColumnCount() - 1) fw.append(",");
            }
            fw.append("\n");

            for (int r = 0; r < modelo.getRowCount(); r++) {
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    Object valor = modelo.getValueAt(r, c);
                    fw.append(valor == null ? "" : valor.toString().replace(",", " "));
                    if (c < modelo.getColumnCount() - 1) fw.append(",");
                }
                fw.append("\n");
            }

            JOptionPane.showMessageDialog(this, "Reporte exportado correctamente");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al exportar: " + e.getMessage());
        }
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

    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> new ReportesView().setVisible(true));
    }
}