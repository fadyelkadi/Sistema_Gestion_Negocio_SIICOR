package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import services.AuditoriaService;

public class AuditoriaView extends javax.swing.JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelFiltros;
    private JPanel panelBotones;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;
    private JLabel lblFechaInicio;
    private JLabel lblFechaFin;
    private JLabel lblUsuario;
    private JLabel lblTabla;
    private JLabel lblAccion;

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtUsuario;
    private JTextField txtTabla;
    private JTextField txtAccion;

    private JButton btnBuscar;
    private JButton btnLimpiar;
    private JButton btnVolver;

    private JTable tablaAuditoria;

    public AuditoriaView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        cargarAuditoria();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelFiltros = new JPanel();
        panelBotones = new JPanel();

        lblTitulo = new JLabel("SIICOR - Auditoría", SwingConstants.LEFT);
        lblSubtitulo = new JLabel("Registro consultable de acciones del sistema", SwingConstants.LEFT);

        lblFechaInicio = new JLabel("Desde:");
        lblFechaFin = new JLabel("Hasta:");
        lblUsuario = new JLabel("Usuario:");
        lblTabla = new JLabel("Tabla:");
        lblAccion = new JLabel("Acción:");

        txtFechaInicio = new JTextField();
        txtFechaFin = new JTextField();
        txtUsuario = new JTextField();
        txtTabla = new JTextField();
        txtAccion = new JTextField();

        btnBuscar = new JButton("Buscar");
        btnLimpiar = new JButton("Limpiar");
        btnVolver = new JButton("Volver");

        tablaAuditoria = new JTable();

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

        panelFiltros.setOpaque(false);
        panelFiltros.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        panelFiltros.setLayout(new java.awt.GridLayout(2, 5, 12, 12));

        lblFechaInicio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFechaFin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTabla.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAccion.setFont(new Font("Segoe UI", Font.BOLD, 13));

        panelFiltros.add(lblFechaInicio);
        panelFiltros.add(lblFechaFin);
        panelFiltros.add(lblUsuario);
        panelFiltros.add(lblTabla);
        panelFiltros.add(lblAccion);

        panelFiltros.add(txtFechaInicio);
        panelFiltros.add(txtFechaFin);
        panelFiltros.add(txtUsuario);
        panelFiltros.add(txtTabla);
        panelFiltros.add(txtAccion);

        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLimpiar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 15));

        configurarBoton(btnBuscar, new Color(33, 150, 243));
        configurarBoton(btnLimpiar, new Color(0, 121, 107));
        configurarBoton(btnVolver, new Color(52, 58, 64));

        btnBuscar.addActionListener(evt -> btnBuscarActionPerformed());
        btnLimpiar.addActionListener(evt -> btnLimpiarActionPerformed());
        btnVolver.addActionListener(evt -> btnVolverActionPerformed());

        panelBotones.setOpaque(false);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 40, 10, 40));
        panelBotones.setLayout(new java.awt.GridLayout(1, 3, 12, 12));
        panelBotones.add(btnVolver);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnLimpiar);

        tablaAuditoria.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Usuario", "Acción", "Tabla", "Fecha", "Detalle"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tablaAuditoria.setRowHeight(28);
        tablaAuditoria.setSelectionBackground(new Color(0, 120, 215));
        tablaAuditoria.setSelectionForeground(Color.WHITE);
        tablaAuditoria.setGridColor(new Color(215, 215, 215));
        tablaAuditoria.setShowGrid(true);
        tablaAuditoria.getTableHeader().setReorderingAllowed(false);
        tablaAuditoria.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaAuditoria);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelContenido.add(panelFiltros, BorderLayout.NORTH);
        panelContenido.add(panelBotones, BorderLayout.CENTER);
        panelContenido.add(scrollTabla, BorderLayout.SOUTH);
        panelContenido.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));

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

    private void btnBuscarActionPerformed() {
        cargarAuditoria();
    }

    private void btnLimpiarActionPerformed() {
        txtFechaInicio.setText("");
        txtFechaFin.setText("");
        txtUsuario.setText("");
        txtTabla.setText("");
        txtAccion.setText("");
        cargarAuditoria();
    }

    private void btnVolverActionPerformed() {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AuditoriaView().setVisible(true);
            }
        });
    }
}