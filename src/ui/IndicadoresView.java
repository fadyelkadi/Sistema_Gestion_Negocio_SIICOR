package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import services.IndicadoresFinancierosService;
import services.IndicadoresFinancierosService.Indicadores;

public class IndicadoresView extends javax.swing.JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelTarjetas;
    private JPanel panelBotones;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;

    private JLabel lblVentasTitulo;
    private JLabel lblCostosTitulo;
    private JLabel lblUtilidadTitulo;
    private JLabel lblMargenTitulo;

    private JLabel lblVentas;
    private JLabel lblCostos;
    private JLabel lblUtilidad;
    private JLabel lblMargen;

    private JButton btnActualizar;
    private JButton btnAtras;

    public IndicadoresView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        cargarIndicadoresTotales();
    }

    private void initComponents() {

        panelPrincipal = new JPanel(new java.awt.BorderLayout());
        panelCabecera = new JPanel(new java.awt.BorderLayout());
        panelContenido = new JPanel(new java.awt.BorderLayout());
        panelTarjetas = new JPanel(new GridLayout(2, 2, 18, 18));
        panelBotones = new JPanel();

        lblTitulo = new JLabel("SIICOR - Indicadores", SwingConstants.LEFT);
        lblSubtitulo = new JLabel("Resumen financiero y rentabilidad general del sistema", SwingConstants.LEFT);

        lblVentasTitulo = new JLabel("VENTAS TOTALES", SwingConstants.CENTER);
        lblCostosTitulo = new JLabel("COSTOS TOTALES", SwingConstants.CENTER);
        lblUtilidadTitulo = new JLabel("UTILIDAD", SwingConstants.CENTER);
        lblMargenTitulo = new JLabel("MARGEN", SwingConstants.CENTER);

        lblVentas = new JLabel("0", SwingConstants.CENTER);
        lblCostos = new JLabel("0", SwingConstants.CENTER);
        lblUtilidad = new JLabel("0", SwingConstants.CENTER);
        lblMargen = new JLabel("0%", SwingConstants.CENTER);

        btnActualizar = new JButton("Actualizar");
        btnAtras = new JButton("Volver");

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

        panelCabecera.add(headerTextos, java.awt.BorderLayout.CENTER);

        panelContenido.setOpaque(false);
        panelContenido.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        panelTarjetas.setOpaque(false);

        configurarTarjeta(lblVentasTitulo, lblVentas);
        configurarTarjeta(lblCostosTitulo, lblCostos);
        configurarTarjeta(lblUtilidadTitulo, lblUtilidad);
        configurarTarjeta(lblMargenTitulo, lblMargen);

        panelTarjetas.add(crearTarjeta(lblVentasTitulo, lblVentas));
        panelTarjetas.add(crearTarjeta(lblCostosTitulo, lblCostos));
        panelTarjetas.add(crearTarjeta(lblUtilidadTitulo, lblUtilidad));
        panelTarjetas.add(crearTarjeta(lblMargenTitulo, lblMargen));

        panelBotones.setOpaque(false);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        btnActualizar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnActualizar.setBackground(new Color(33, 150, 243));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        btnActualizar.setPreferredSize(new Dimension(140, 46));
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnAtras.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnAtras.setBackground(new Color(52, 58, 64));
        btnAtras.setForeground(Color.WHITE);
        btnAtras.setFocusPainted(false);
        btnAtras.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        btnAtras.setPreferredSize(new Dimension(140, 46));
        btnAtras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAtrasActionPerformed(evt);
            }
        });

        panelBotones.add(btnAtras);
        panelBotones.add(btnActualizar);

        panelContenido.add(panelTarjetas, java.awt.BorderLayout.CENTER);
        panelContenido.add(panelBotones, java.awt.BorderLayout.SOUTH);

        panelPrincipal.add(panelCabecera, java.awt.BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, java.awt.BorderLayout.CENTER);

        setContentPane(panelPrincipal);
        pack();
    }

    private void configurarTarjeta(JLabel titulo, JLabel valor) {
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(new Color(90, 90, 90));

        valor.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valor.setForeground(new Color(25, 25, 25));
    }

    private JPanel crearTarjeta(JLabel titulo, JLabel valor) {
        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(22, 18, 22, 18)
        ));
        tarjeta.setLayout(new javax.swing.BoxLayout(tarjeta, javax.swing.BoxLayout.Y_AXIS));

        titulo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        valor.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        tarjeta.add(titulo);
        tarjeta.add(javax.swing.Box.createVerticalStrut(10));
        tarjeta.add(valor);

        return tarjeta;
    }

    private void cargarIndicadoresTotales() {
        try {
            IndicadoresFinancierosService service = new IndicadoresFinancierosService();
            Indicadores ind = service.calcularIndicadoresTotales();

            lblVentas.setText(String.format("%.2f", ind.totalVendido));
            lblCostos.setText(String.format("%.2f", ind.totalCosto));
            lblUtilidad.setText(String.format("%.2f", ind.utilidad));
            lblMargen.setText(String.format("%.2f%%", ind.margen));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar indicadores: " + e.getMessage());
        }
    }

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {
        cargarIndicadoresTotales();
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
                new IndicadoresView().setVisible(true);
            }
        });
    }

 
}