package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import services.AuditoriaService;
import ui.CustomUIComponents.RoundedPanel;

public class AuditoriaView extends JFrame {

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtUsuario;
    private JTextField txtTabla;
    private JTextField txtAccion;

    private JButton btnBuscar;
    private JButton btnLimpiar;

    private JTable tablaAuditoria;
    private JScrollPane scrollTabla;

    public AuditoriaView() {
        initComponents();
        configurarVentana();
        cargarAuditoria();
    }

    private void configurarVentana() {
        setTitle("SIICOR - Auditoría");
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

    private JPanel createFieldWrapper(String labelText, java.awt.Component field) {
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
            sidebarPanel.add(createSidebarButton(alertasText, IconDrawer.IconType.ALERTAS, false, e -> navigate(new AlertasView())));
            sidebarPanel.add(createSidebarButton("Auditoría", IconDrawer.IconType.AUDITORIA, true, null));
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
        JLabel lblTitle = new JLabel("Auditoría");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        JLabel lblSubtitulo = new JLabel("Registro consultable de acciones del sistema");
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
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 20));
        centerWrapper.setOpaque(false);

        // 1. Form Card (Filtros)
        RoundedPanel formCard = new RoundedPanel(20, Color.WHITE);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(10, 10, 10, 10);
        g.weightx = 1.0;

        txtFechaInicio = createStyledTextField();
        txtFechaInicio.setEditable(false);
        JPanel panelFechaInicio = new JPanel(new BorderLayout());
        panelFechaInicio.setOpaque(false);
        JButton btnCalendario1 = new JButton("📅");
        btnCalendario1.addActionListener(e -> {
            ui.CustomUIComponents.DatePicker dp = new ui.CustomUIComponents.DatePicker(this);
            String fecha = dp.setPickedDate();
            if (!fecha.isEmpty()) txtFechaInicio.setText(fecha);
        });
        panelFechaInicio.add(txtFechaInicio, BorderLayout.CENTER);
        panelFechaInicio.add(btnCalendario1, BorderLayout.EAST);
        g.gridx = 0; g.gridy = 0; formCard.add(createFieldWrapper("DESDE", panelFechaInicio), g);

        txtFechaFin = createStyledTextField();
        txtFechaFin.setEditable(false);
        JPanel panelFechaFin = new JPanel(new BorderLayout());
        panelFechaFin.setOpaque(false);
        JButton btnCalendario2 = new JButton("📅");
        btnCalendario2.addActionListener(e -> {
            ui.CustomUIComponents.DatePicker dp = new ui.CustomUIComponents.DatePicker(this);
            String fecha = dp.setPickedDate();
            if (!fecha.isEmpty()) txtFechaFin.setText(fecha);
        });
        panelFechaFin.add(txtFechaFin, BorderLayout.CENTER);
        panelFechaFin.add(btnCalendario2, BorderLayout.EAST);
        g.gridx = 1; g.gridy = 0; formCard.add(createFieldWrapper("HASTA", panelFechaFin), g);

        txtUsuario = createStyledTextField();
        g.gridx = 2; g.gridy = 0; formCard.add(createFieldWrapper("USUARIO", txtUsuario), g);

        txtTabla = createStyledTextField();
        g.gridx = 0; g.gridy = 1; formCard.add(createFieldWrapper("TABLA", txtTabla), g);

        txtAccion = createStyledTextField();
        g.gridx = 1; g.gridy = 1; formCard.add(createFieldWrapper("ACCIÓN", txtAccion), g);

        // Botones de filtro
        JPanel panelBotonesFiltro = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 0));
        panelBotonesFiltro.setOpaque(false);

        btnBuscar = new JButton("Buscar");
        btnLimpiar = new JButton("Limpiar");

        configurarBoton(btnBuscar, COLOR_PRIMARY_DARK);
        configurarBoton(btnLimpiar, COLOR_PRIMARY_DARK);

        btnBuscar.addActionListener(evt -> cargarAuditoria());
        btnLimpiar.addActionListener(evt -> btnLimpiarActionPerformed());

        panelBotonesFiltro.add(btnLimpiar);
        panelBotonesFiltro.add(btnBuscar);
        
        g.gridx = 2; g.gridy = 1; g.anchor = GridBagConstraints.SOUTH; formCard.add(panelBotonesFiltro, g);

        centerWrapper.add(formCard, BorderLayout.NORTH);

        // 2. Table Card
        RoundedPanel tableCard = new RoundedPanel(20, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        tablaAuditoria = new JTable();
        tablaAuditoria.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Usuario", "Acción", "Tabla", "Fecha", "Detalle"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        
        tablaAuditoria.setRowHeight(30);
        tablaAuditoria.setSelectionBackground(new Color(0, 120, 215));
        tablaAuditoria.setSelectionForeground(Color.WHITE);
        tablaAuditoria.setGridColor(new Color(215, 215, 215));
        tablaAuditoria.setShowGrid(true);
        tablaAuditoria.getTableHeader().setReorderingAllowed(false);
        tablaAuditoria.getTableHeader().setResizingAllowed(false);
        tablaAuditoria.setFillsViewportHeight(true);

        scrollTabla = new JScrollPane(tablaAuditoria);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollTabla, BorderLayout.CENTER);

        centerWrapper.add(tableCard, BorderLayout.CENTER);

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

    private void cargarAuditoria() {
        try {
            AuditoriaService service = new AuditoriaService();
            DefaultTableModel modelo = service.consultar(
                txtFechaInicio.getText().trim(),
                txtFechaFin.getText().trim(),
                txtUsuario.getText().trim(),
                txtTabla.getText().trim(),
                txtAccion.getText().trim()
            );
            tablaAuditoria.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar auditoría: " + e.getMessage());
        }
    }

    private void btnLimpiarActionPerformed() {
        txtFechaInicio.setText("");
        txtFechaFin.setText("");
        txtUsuario.setText("");
        txtTabla.setText("");
        txtAccion.setText("");
        cargarAuditoria();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            new AuditoriaView().setVisible(true);
        });
    }
}