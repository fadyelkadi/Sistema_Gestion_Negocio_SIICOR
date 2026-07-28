package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuPrincipalView extends javax.swing.JFrame {

private JPanel jPanel1;
private JPanel headerPanel;
private JPanel panelContenedor;
private JPanel panelBotones;
private JLabel jLabel1;
private JLabel jLabel2;

private JButton btnInventario;
private JButton btnVentas;
private JButton btnReportes;
private JButton btnFallas;
private JButton btnAlertas;
private JButton btnIndicadores;
private JButton btnUsuarios;
private JButton btnAuditoria;

public MenuPrincipalView() {
    initComponents();
    WindowConfig.configurarPrincipal(this);
}

@SuppressWarnings("unchecked")
private void initComponents() {

    jPanel1 = new JPanel(new BorderLayout());
    headerPanel = new JPanel(new BorderLayout());
    panelContenedor = new JPanel(new BorderLayout());
    panelBotones = new JPanel(new GridLayout(4, 2, 18, 18));

    jLabel1 = new JLabel("SIICOR", SwingConstants.CENTER);
    jLabel2 = new JLabel("Panel principal de gestión", SwingConstants.CENTER);

    btnInventario = new JButton("Inventario");
    btnVentas = new JButton("Ventas");
    btnReportes = new JButton("Reportes");
    btnFallas = new JButton("Fallas");
    btnAlertas = new JButton("Alertas");
    btnIndicadores = new JButton("Indicadores");
    btnUsuarios = new JButton("Usuarios");
    btnAuditoria = new JButton("Auditoría");

    setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

    jPanel1.setBackground(new Color(245, 246, 248));

    headerPanel.setBackground(new Color(25, 30, 36));
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 30));
    jLabel1.setForeground(Color.WHITE);

    jLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    jLabel2.setForeground(new Color(220, 220, 220));

    JPanel headerTextos = new JPanel();
    headerTextos.setOpaque(false);
    headerTextos.setLayout(new javax.swing.BoxLayout(headerTextos, javax.swing.BoxLayout.Y_AXIS));
    headerTextos.add(jLabel1);
    headerTextos.add(jLabel2);

    headerPanel.add(headerTextos, BorderLayout.CENTER);

    panelContenedor.setOpaque(false);
    panelContenedor.setBorder(BorderFactory.createEmptyBorder(30, 60, 40, 60));

    panelBotones.setOpaque(false);
    panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    configurarBoton(btnInventario, new Color(52, 58, 64));
    btnInventario.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnInventarioActionPerformed(evt);
        }
    });

    configurarBoton(btnVentas, new Color(52, 58, 64));
    btnVentas.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnVentasActionPerformed(evt);
        }
    });

    configurarBoton(btnReportes, new Color(52, 58, 64));
    btnReportes.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnReportesActionPerformed(evt);
        }
    });

    configurarBoton(btnFallas, new Color(52, 58, 64));
    btnFallas.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnFallasActionPerformed(evt);
        }
    });

    configurarBoton(btnAlertas, new Color(52, 58, 64));
    btnAlertas.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnAlertasActionPerformed(evt);
        }
    });

    configurarBoton(btnIndicadores, new Color(52, 58, 64));
    btnIndicadores.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnIndicadoresActionPerformed(evt);
        }
    });

    configurarBoton(btnUsuarios, new Color(123, 31, 162));
    btnUsuarios.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnUsuariosActionPerformed(evt);
        }
    });

    configurarBoton(btnAuditoria, new Color(96, 125, 139));
    btnAuditoria.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnAuditoriaActionPerformed(evt);
        }
    });

    panelBotones.add(btnInventario);
    panelBotones.add(btnVentas);
    panelBotones.add(btnReportes);
    panelBotones.add(btnFallas);
    panelBotones.add(btnAlertas);
    panelBotones.add(btnIndicadores);
    panelBotones.add(btnUsuarios);
    panelBotones.add(btnAuditoria);

    panelContenedor.add(panelBotones, BorderLayout.CENTER);

    jPanel1.add(headerPanel, BorderLayout.NORTH);
    jPanel1.add(panelContenedor, BorderLayout.CENTER);

    setContentPane(jPanel1);
    pack();
}

private void configurarBoton(JButton boton, Color colorFondo) {
    boton.setFont(new Font("Segoe UI", Font.BOLD, 18));
    boton.setBackground(colorFondo);
    boton.setForeground(Color.WHITE);
    boton.setFocusPainted(false);
    boton.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    boton.setOpaque(true);
    boton.setPreferredSize(new Dimension(220, 80));
}

private void btnInventarioActionPerformed(java.awt.event.ActionEvent evt) {
    InventarioView v = new InventarioView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnVentasActionPerformed(java.awt.event.ActionEvent evt) {
    VentasView v = new VentasView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnReportesActionPerformed(java.awt.event.ActionEvent evt) {
    ReportesView v = new ReportesView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnFallasActionPerformed(java.awt.event.ActionEvent evt) {
    FallasView v = new FallasView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnAlertasActionPerformed(java.awt.event.ActionEvent evt) {
    AlertasView v = new AlertasView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnIndicadoresActionPerformed(java.awt.event.ActionEvent evt) {
    IndicadoresView v = new IndicadoresView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnUsuariosActionPerformed(java.awt.event.ActionEvent evt) {
    UsuariosView v = new UsuariosView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

private void btnAuditoriaActionPerformed(java.awt.event.ActionEvent evt) {
    AuditoriaView v = new AuditoriaView();
    v.setLocationRelativeTo(null);
    v.setVisible(true);
    this.dispose();
}

public static void main(String args[]) {
    java.awt.EventQueue.invokeLater(new Runnable() {
        public void run() {
            new MenuPrincipalView().setVisible(true);
        }
    });
}

}
