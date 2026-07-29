package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import services.AlertaReordenService;
import ui.CustomUIComponents.RoundedPanel;

public class AlertasView extends JFrame {

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;

    private JButton btnActualizar;
    private JTable tablaAlertas;
    private JScrollPane scrollTabla;

    public AlertasView() {
        initComponents();
        configurarVentana();
        cargarAlertas();
    }

    private void configurarVentana() {
        setTitle("SIICOR - Alertas");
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
            sidebarPanel.add(createSidebarButton(alertasText, IconDrawer.IconType.ALERTAS, true, null));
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
        JLabel lblTitle = new JLabel("Alertas");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        JLabel lblSubtitulo = new JLabel("Control de stock bajo y reabastecimiento");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(COLOR_TEXT_MUTED);
        titlePanel.add(lblTitle);
        titlePanel.add(lblSubtitulo);

        JPanel userPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        String usrName = util.Session.getUsuarioLogueado();
        JLabel lblUser = new JLabel(usrName.substring(0, 1).toUpperCase() + usrName.substring(1).toLowerCase(), IconDrawer.getIcon(IconDrawer.IconType.USUARIOS, 16, 16, COLOR_TEXT_DARK), SwingConstants.RIGHT);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(COLOR_TEXT_DARK);
        userPanel.add(lblUser);

        topHeaderPanel.add(titlePanel, BorderLayout.WEST);
        topHeaderPanel.add(userPanel, BorderLayout.EAST);

        // CONTENIDO PRINCIPAL
        RoundedPanel tableCard = new RoundedPanel(20, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        tablaAlertas = new JTable();
        tablaAlertas.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Producto", "Stock Mínimo", "Stock Actual", "Fecha", "Estado"}
        ) {
            Class[] types = new Class[]{
                Object.class, Object.class, Object.class, Object.class, Object.class, Object.class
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
        
        tablaAlertas.setRowHeight(30);
        tablaAlertas.setSelectionBackground(new Color(0, 120, 215));
        tablaAlertas.setSelectionForeground(Color.WHITE);
        tablaAlertas.setGridColor(new Color(215, 215, 215));
        tablaAlertas.setShowGrid(true);
        tablaAlertas.getTableHeader().setReorderingAllowed(false);
        tablaAlertas.getTableHeader().setResizingAllowed(false);
        tablaAlertas.setFillsViewportHeight(true);

        scrollTabla = new JScrollPane(tablaAlertas);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollTabla, BorderLayout.CENTER);

        // Botones Card (Footer)
        JPanel footerButtons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 0));
        footerButtons.setOpaque(false);

        btnActualizar = new JButton("Actualizar");

        configurarBoton(btnActualizar, COLOR_PRIMARY_DARK);

        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());

        footerButtons.add(btnActualizar);
        
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setOpaque(false);
        centerWrapper.add(tableCard, BorderLayout.CENTER);
        centerWrapper.add(footerButtons, BorderLayout.SOUTH);

        mainContentPanel.add(topHeaderPanel, BorderLayout.NORTH);
        mainContentPanel.add(centerWrapper, BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);
    }

    private void cargarAlertas() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql =
                "SELECT a.id, p.nombre, a.stock_minimo, a.stock_actual, a.fecha_generada, a.estado " +
                "FROM alertas_reorden a " +
                "JOIN productos p ON p.id = a.id_producto " +
                "ORDER BY a.fecha_generada DESC";

            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Stock Mínimo", "Stock Actual", "Fecha", "Estado"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("stock_minimo"),
                    rs.getInt("stock_actual"),
                    rs.getString("fecha_generada"),
                    rs.getString("estado")
                });
            }

            tablaAlertas.setModel(modelo);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar alertas: " + e.getMessage());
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

    private void btnActualizarActionPerformed() {
        cargarAlertas();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            new AlertasView().setVisible(true);
        });
    }
}