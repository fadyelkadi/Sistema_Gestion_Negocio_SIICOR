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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import services.UsuarioService;
import ui.CustomUIComponents.RoundedPanel;

public class UsuariosView extends JFrame {

    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;

    private JLabel lblUsuario;
    private JLabel lblClave;
    private JLabel lblRol;
    private JLabel lblEstado;

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JComboBox<String> cbRol;
    private JComboBox<String> cbEstado;

    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnActivar;
    private JButton btnDesactivar;

    private JTable tablaUsuarios;
    private JScrollPane scrollTabla;

    public UsuariosView() {
        initComponents();
        WindowConfig.configurarSecundaria(this);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        configurarTabla();
        cargarUsuarios();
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
            sidebarPanel.add(createSidebarButton("Usuarios", IconDrawer.IconType.USUARIOS, true, null));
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
        JLabel lblTitle = new JLabel("Usuarios");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        JLabel lblDate = new JLabel("Administración de accesos, roles y estados");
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
        JPanel dashboardBody = new JPanel(new BorderLayout(20, 0));
        dashboardBody.setOpaque(false);

        // FORM PANEL (Left)
        RoundedPanel formContainer = new RoundedPanel(20, Color.WHITE);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formContainer.setPreferredSize(new Dimension(350, 0));

        JLabel lblFormTitle = new JLabel("Datos del Usuario");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblFormTitle.setForeground(COLOR_PRIMARY_DARK);
        formContainer.add(lblFormTitle);
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));

        lblUsuario = new JLabel("USUARIO");
        lblClave = new JLabel("CLAVE");
        lblRol = new JLabel("ROL");
        lblEstado = new JLabel("ESTADO");

        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsuario.setForeground(COLOR_TEXT_MUTED);
        lblClave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblClave.setForeground(COLOR_TEXT_MUTED);
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRol.setForeground(COLOR_TEXT_MUTED);
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstado.setForeground(COLOR_TEXT_MUTED);

        txtUsuario = new JTextField();
        txtClave = new JPasswordField();
        cbRol = new JComboBox<>(new String[]{"ADMIN", "OPERADOR", "SUPERVISOR"});
        cbEstado = new JComboBox<>(new String[]{"ACTIVO", "INACTIVO"});

        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txtClave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        cbRol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        cbEstado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtClave.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbRol.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbEstado.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtClave.setToolTipText("Deja vacío para conservar la clave actual al actualizar");

        // Form Fields
        lblUsuario.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        txtUsuario.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        lblClave.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        txtClave.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        lblRol.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        cbRol.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        lblEstado.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        cbEstado.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        formContainer.add(lblUsuario);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(txtUsuario);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));

        formContainer.add(lblClave);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(txtClave);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));

        formContainer.add(lblRol);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(cbRol);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));

        formContainer.add(lblEstado);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(cbEstado);
        formContainer.add(Box.createRigidArea(new Dimension(0, 25)));

        // Buttons
        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setOpaque(false);
        panelBotones.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        panelBotones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnActivar = new JButton("Activar");
        btnDesactivar = new JButton("Desactivar");

        configurarBoton(btnGuardar, COLOR_PRIMARY_DARK);
        configurarBoton(btnActualizar, COLOR_PRIMARY_DARK);
        configurarBoton(btnActivar, COLOR_PRIMARY_DARK);
        configurarBoton(btnDesactivar, COLOR_PRIMARY_DARK);
        
        btnDesactivar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnDesactivar.setBackground(new Color(198, 40, 40));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnDesactivar.setBackground(COLOR_PRIMARY_DARK);
            }
        });

        btnGuardar.addActionListener(evt -> btnGuardarActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnActivar.addActionListener(evt -> btnActivarActionPerformed());
        btnDesactivar.addActionListener(evt -> btnDesactivarActionPerformed());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnActivar);
        panelBotones.add(btnDesactivar);

        formContainer.add(panelBotones);
        formContainer.add(Box.createVerticalGlue());

        // TABLE PANEL (Right)
        RoundedPanel tableContainer = new RoundedPanel(20, Color.WHITE);
        tableContainer.setLayout(new BorderLayout(10, 10));
        tableContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTableTitle = new JLabel("Lista de Usuarios");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTableTitle.setForeground(COLOR_PRIMARY_DARK);
        tableContainer.add(lblTableTitle, BorderLayout.NORTH);

        tablaUsuarios = new JTable();
        tablaUsuarios.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Usuario", "Rol", "Estado"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tablaUsuarios.setRowHeight(28);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaUsuarios.getTableHeader().setBackground(new Color(245, 245, 245));
        tablaUsuarios.getTableHeader().setReorderingAllowed(false);
        tablaUsuarios.getTableHeader().setResizingAllowed(false);

        tablaUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tablaUsuarios.getSelectedRow();
                if (fila != -1) {
                    txtUsuario.setText(tablaUsuarios.getValueAt(fila, 1).toString());
                    txtClave.setText("");
                    cbRol.setSelectedItem(tablaUsuarios.getValueAt(fila, 2).toString());
                    cbEstado.setSelectedItem(tablaUsuarios.getValueAt(fila, 3).toString());
                }
            }
        });

        scrollTabla = new JScrollPane(tablaUsuarios);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        tableContainer.add(scrollTabla, BorderLayout.CENTER);

        dashboardBody.add(formContainer, BorderLayout.WEST);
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
        boton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        boton.setOpaque(true);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void configurarTabla() {
        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(120);
        tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(100);
    }

    private void cargarUsuarios() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql = "SELECT id, usuario, rol, estado FROM usuarios ORDER BY id DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"ID", "Usuario", "Rol", "Estado"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("usuario"),
                    rs.getString("rol"),
                    rs.getString("estado")
                });
            }

            tablaUsuarios.setModel(modelo);
            configurarTabla();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar usuarios: " + e.getMessage());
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
        if (txtUsuario.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete el usuario");
            return false;
        }
        return true;
    }

    private void limpiarCampos() {
        txtUsuario.setText("");
        txtClave.setText("");
        cbRol.setSelectedIndex(0);
        cbEstado.setSelectedIndex(0);
        tablaUsuarios.clearSelection();
    }

    private String obtenerClaveActual(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql = "SELECT clave FROM usuarios WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("clave");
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

        return "";
    }

    private void btnGuardarActionPerformed() {
        if (!validarCampos()) return;

        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword()).trim();
        String rol = cbRol.getSelectedItem().toString();
        String estado = cbEstado.getSelectedItem().toString();

        if (clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una clave");
            return;
        }

        try {
            UsuarioService service = new UsuarioService();
            service.insertar(usuario, clave, rol, estado);

            JOptionPane.showMessageDialog(this, "Usuario guardado correctamente");
            limpiarCampos();
            cargarUsuarios();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void btnActualizarActionPerformed() {
        int fila = tablaUsuarios.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }

        if (!validarCampos()) return;

        try {
            int id = Integer.parseInt(tablaUsuarios.getValueAt(fila, 0).toString());
            String usuario = txtUsuario.getText().trim();
            String claveNueva = new String(txtClave.getPassword()).trim();
            String claveFinal = claveNueva.isEmpty() ? obtenerClaveActual(id) : claveNueva;
            String rol = cbRol.getSelectedItem().toString();
            String estado = cbEstado.getSelectedItem().toString();

            UsuarioService service = new UsuarioService();
            service.actualizar(id, usuario, claveFinal, rol, estado);

            JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente");
            limpiarCampos();
            cargarUsuarios();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void btnActivarActionPerformed() {
        int fila = tablaUsuarios.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }

        try {
            int id = Integer.parseInt(tablaUsuarios.getValueAt(fila, 0).toString());

            UsuarioService service = new UsuarioService();
            service.cambiarEstado(id, "ACTIVO");

            JOptionPane.showMessageDialog(this, "Usuario activado");
            cargarUsuarios();
            limpiarCampos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void btnDesactivarActionPerformed() {
        int fila = tablaUsuarios.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }

        try {
            int id = Integer.parseInt(tablaUsuarios.getValueAt(fila, 0).toString());

            UsuarioService service = new UsuarioService();
            service.cambiarEstado(id, "INACTIVO");

            JOptionPane.showMessageDialog(this, "Usuario desactivado");
            cargarUsuarios();
            limpiarCampos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UsuariosView().setVisible(true));
    }
}