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

public class FallasView extends javax.swing.JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelBotones;

    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblSubtitulo;

    private JButton btnActualizar;
    private JButton btnAtras;

    private JTable tablaFallas;

    public FallasView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        cargarFallas();
    }

    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelBotones = new JPanel();

        lblTitulo = new javax.swing.JLabel("SIICOR - Fallas", SwingConstants.LEFT);
        lblSubtitulo = new javax.swing.JLabel("Registro de incidencias y eventos del sistema", SwingConstants.LEFT);

        btnActualizar = new JButton("Actualizar");
        btnAtras = new JButton("Volver");

        tablaFallas = new JTable();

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

        tablaFallas.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Fecha", "Descripción", "Estado"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tablaFallas.setRowHeight(28);
        tablaFallas.setSelectionBackground(new Color(0, 120, 215));
        tablaFallas.setSelectionForeground(Color.WHITE);
        tablaFallas.setGridColor(new Color(215, 215, 215));
        tablaFallas.setShowGrid(true);
        tablaFallas.getTableHeader().setReorderingAllowed(false);
        tablaFallas.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaFallas);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        panelContenido.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        panelContenido.add(scrollTabla, BorderLayout.CENTER);

        panelBotones.setOpaque(false);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        configurarBoton(btnActualizar, new Color(33, 150, 243));
        configurarBoton(btnAtras, new Color(52, 58, 64));

        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnAtras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtrasActionPerformed(evt);
            }
        });

        panelBotones.add(btnAtras);
        panelBotones.add(btnActualizar);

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

    private void cargarFallas() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();

            String sql = "SELECT id, fecha, descripcion, estado FROM fallas ORDER BY fecha DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"ID", "Fecha", "Descripción", "Estado"}, 0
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
                    rs.getString("descripcion"),
                    rs.getString("estado")
                });
            }

            tablaFallas.setModel(modelo);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar fallas: " + e.getMessage());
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
        cargarFallas();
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
                new FallasView().setVisible(true);
            }
        });
    }

  
}