package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import services.AlertaReordenService;

public class AlertasView extends javax.swing.JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelBotones;

    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblSubtitulo;

    private JButton btnActualizar;
    private JButton btnGenerar;
    private JButton btnAtender;
    private JButton btnAtras;

    private JTable tablaAlertas;

    public AlertasView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        cargarAlertas();
    }

    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelBotones = new JPanel();

        lblTitulo = new javax.swing.JLabel("SIICOR - Alertas", SwingConstants.LEFT);
        lblSubtitulo = new javax.swing.JLabel("Control de stock bajo y reabastecimiento", SwingConstants.LEFT);

        btnActualizar = new JButton("Actualizar");
        btnGenerar = new JButton("Generar Alertas");
        btnAtender = new JButton("Atender");
        btnAtras = new JButton("Volver");

        tablaAlertas = new JTable();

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

        tablaAlertas.setRowHeight(28);
        tablaAlertas.setSelectionBackground(new Color(0, 120, 215));
        tablaAlertas.setSelectionForeground(Color.WHITE);
        tablaAlertas.setGridColor(new Color(215, 215, 215));
        tablaAlertas.setShowGrid(true);
        tablaAlertas.getTableHeader().setReorderingAllowed(false);
        tablaAlertas.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaAlertas);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelContenido.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        panelContenido.add(scrollTabla, BorderLayout.CENTER);

        panelBotones.setOpaque(false);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        configurarBoton(btnAtras, new Color(52, 58, 64));
        configurarBoton(btnActualizar, new Color(33, 150, 243));
        configurarBoton(btnGenerar, new Color(0, 121, 107));
        configurarBoton(btnAtender, new Color(198, 40, 40));

        btnAtras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtrasActionPerformed(evt);
            }
        });

        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnGenerar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarActionPerformed(evt);
            }
        });

        btnAtender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtenderActionPerformed(evt);
            }
        });

        panelBotones.add(btnAtras);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnGenerar);
        panelBotones.add(btnAtender);

        panelContenido.add(panelBotones, BorderLayout.SOUTH);

        panelPrincipal.add(panelCabecera, BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        setContentPane(panelPrincipal);
        pack();
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        boton.setPreferredSize(new Dimension(150, 46));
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

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {
        cargarAlertas();
    }

    private void btnGenerarActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            AlertaReordenService service = new AlertaReordenService();
            service.generarAlertasAutomaticas();
            cargarAlertas();
            JOptionPane.showMessageDialog(this, "Alertas generadas correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar alertas: " + e.getMessage());
        }
    }

    private void btnAtenderActionPerformed(java.awt.event.ActionEvent evt) {
        int fila = tablaAlertas.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una alerta");
            return;
        }

        int idAlerta = Integer.parseInt(tablaAlertas.getValueAt(fila, 0).toString());

        try {
            AlertaReordenService service = new AlertaReordenService();
            service.marcarComoAtendida(idAlerta);
            cargarAlertas();
            JOptionPane.showMessageDialog(this, "Alerta marcada como atendida");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al atender alerta: " + e.getMessage());
        }
    }

    private void btnAtrasActionPerformed(java.awt.event.ActionEvent evt) {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AlertasView().setVisible(true);
            }
        });
    }

}