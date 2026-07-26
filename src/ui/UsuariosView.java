package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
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
import services.UsuarioService;

public class UsuariosView extends JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelIzquierdo;
    private JPanel panelDerecho;
    private JPanel panelBotones;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;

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
    private JButton btnAuditoria;
    private JButton btnVolver;

    private JTable tablaUsuarios;
    private JScrollPane scrollTabla;

    public UsuariosView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        configurarTabla();
        cargarUsuarios();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelIzquierdo = new JPanel();
        panelDerecho = new JPanel(new BorderLayout());
        panelBotones = new JPanel();

        lblTitulo = new JLabel("SIICOR - Usuarios", SwingConstants.LEFT);
        lblSubtitulo = new JLabel("Administración de accesos, roles y estados", SwingConstants.LEFT);

        lblUsuario = new JLabel("USUARIO");
        lblClave = new JLabel("CLAVE");
        lblRol = new JLabel("ROL");
        lblEstado = new JLabel("ESTADO");

        txtUsuario = new JTextField();
        txtClave = new JPasswordField();
        cbRol = new JComboBox<>(new String[]{"ADMIN", "OPERADOR", "SUPERVISOR"});
        cbEstado = new JComboBox<>(new String[]{"ACTIVO", "INACTIVO"});

        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnActivar = new JButton("Activar");
        btnDesactivar = new JButton("Desactivar");
        btnAuditoria = new JButton("Auditoría");
        btnVolver = new JButton("Volver");

        tablaUsuarios = new JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        panelPrincipal.setBackground(new Color(240, 242, 245));

        panelCabecera.setBackground(new Color(25, 30, 36));
        panelCabecera.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);

        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(220, 220, 220));

        JPanel headerTextos = new JPanel();
        headerTextos.setOpaque(false);
        headerTextos.setLayout(new javax.swing.BoxLayout(headerTextos, javax.swing.BoxLayout.Y_AXIS));
        headerTextos.add(lblTitulo);
        headerTextos.add(lblSubtitulo);

        panelCabecera.add(headerTextos, BorderLayout.CENTER);

        panelIzquierdo.setBackground(new Color(240, 242, 245));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelIzquierdo.setLayout(new javax.swing.BoxLayout(panelIzquierdo, javax.swing.BoxLayout.Y_AXIS));

        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblClave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRol.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtClave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbRol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbEstado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        txtClave.setToolTipText("Deja vacío para conservar la clave actual al actualizar");

        configurarBoton(btnGuardar, new Color(33, 150, 243));
        configurarBoton(btnActualizar, new Color(46, 125, 50));
        configurarBoton(btnActivar, new Color(0, 121, 107));
        configurarBoton(btnDesactivar, new Color(198, 40, 40));
        configurarBoton(btnAuditoria, new Color(96, 125, 139));
        configurarBoton(btnVolver, new Color(52, 58, 64));

        btnGuardar.addActionListener(evt -> btnGuardarActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnActivar.addActionListener(evt -> btnActivarActionPerformed());
        btnDesactivar.addActionListener(evt -> btnDesactivarActionPerformed());
        btnAuditoria.addActionListener(evt -> btnAuditoriaActionPerformed());
        btnVolver.addActionListener(evt -> btnVolverActionPerformed());

        panelBotones.setOpaque(false);
        panelBotones.setLayout(new GridLayout(3, 2, 12, 12));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnActivar);
        panelBotones.add(btnDesactivar);
        panelBotones.add(btnAuditoria);
        panelBotones.add(btnVolver);

        panelIzquierdo.add(lblUsuario);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtUsuario);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblClave);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(txtClave);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblRol);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(cbRol);
        panelIzquierdo.add(space(14));

        panelIzquierdo.add(lblEstado);
        panelIzquierdo.add(space(6));
        panelIzquierdo.add(cbEstado);
        panelIzquierdo.add(space(24));

        panelIzquierdo.add(panelBotones);

        panelDerecho.setBackground(new Color(240, 242, 245));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));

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
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        panelContenido.add(panelIzquierdo, BorderLayout.WEST);
        panelContenido.add(panelDerecho, BorderLayout.CENTER);

        panelPrincipal.add(panelCabecera, BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        setContentPane(panelPrincipal);
        pack();
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        boton.setOpaque(true);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    private JComponent space(int height) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(1, height));
        return p;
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

    private void btnAuditoriaActionPerformed() {
        AuditoriaView v = new AuditoriaView();
        v.setLocationRelativeTo(null);
        v.setVisible(true);
        this.dispose();
    }

    private void btnVolverActionPerformed() {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UsuariosView().setVisible(true));
    }
}