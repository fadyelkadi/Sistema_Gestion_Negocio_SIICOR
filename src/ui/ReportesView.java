package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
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

public class ReportesView extends javax.swing.JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelFiltros;
    private JPanel panelResumen;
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

    private JLabel lblFechaInicio;
    private JLabel lblFechaFin;

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;

    private JButton btnBuscar;
    private JButton btnTop;
    private JButton btnActualizar;
    private JButton btnExportar;
    private JButton btnVolver;

    private JTable tablaReportes;

    public ReportesView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        cargarReporteGeneral();
        cargarResumenGeneral();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelFiltros = new JPanel();
        panelResumen = new JPanel();
        panelBotones = new JPanel();

        lblTitulo = new JLabel("SIICOR - Reportes", SwingConstants.LEFT);
        lblSubtitulo = new JLabel("Ventas, rentabilidad y productos más vendidos", SwingConstants.LEFT);

        lblVentasTitulo = new JLabel("VENTAS TOTALES", SwingConstants.CENTER);
        lblCostosTitulo = new JLabel("COSTOS TOTALES", SwingConstants.CENTER);
        lblUtilidadTitulo = new JLabel("UTILIDAD", SwingConstants.CENTER);
        lblMargenTitulo = new JLabel("MARGEN", SwingConstants.CENTER);

        lblVentas = new JLabel("0", SwingConstants.CENTER);
        lblCostos = new JLabel("0", SwingConstants.CENTER);
        lblUtilidad = new JLabel("0", SwingConstants.CENTER);
        lblMargen = new JLabel("0%", SwingConstants.CENTER);

        lblFechaInicio = new JLabel("Desde:");
        lblFechaFin = new JLabel("Hasta:");

        txtFechaInicio = new JTextField();
        txtFechaFin = new JTextField();

        btnBuscar = new JButton("Buscar");
        btnTop = new JButton("Más Vendidos");
        btnActualizar = new JButton("Actualizar");
        btnExportar = new JButton("Exportar CSV");
        btnVolver = new JButton("Volver");

        tablaReportes = new JTable();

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

        lblFechaInicio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFechaFin.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtFechaInicio.setPreferredSize(new Dimension(140, 32));
        txtFechaFin.setPreferredSize(new Dimension(140, 32));

        configurarBoton(btnBuscar, new Color(33, 150, 243));
        configurarBoton(btnTop, new Color(0, 121, 107));
        configurarBoton(btnActualizar, new Color(46, 125, 50));
        configurarBoton(btnExportar, new Color(123, 31, 162));
        configurarBoton(btnVolver, new Color(52, 58, 64));

        btnBuscar.addActionListener(evt -> btnBuscarActionPerformed());
        btnTop.addActionListener(evt -> btnTopActionPerformed());
        btnActualizar.addActionListener(evt -> btnActualizarActionPerformed());
        btnExportar.addActionListener(evt -> btnExportarActionPerformed());
        btnVolver.addActionListener(evt -> btnVolverActionPerformed());

        panelFiltros.add(lblFechaInicio);
        panelFiltros.add(txtFechaInicio);
        panelFiltros.add(javax.swing.Box.createHorizontalStrut(16));
        panelFiltros.add(lblFechaFin);
        panelFiltros.add(txtFechaFin);
        panelFiltros.add(javax.swing.Box.createHorizontalStrut(16));
        panelFiltros.add(btnBuscar);
        panelFiltros.add(btnTop);
        panelFiltros.add(btnActualizar);
        panelFiltros.add(btnExportar);
        panelFiltros.add(btnVolver);

        panelResumen.setOpaque(false);
        panelResumen.setLayout(new java.awt.GridLayout(2, 2, 18, 18));
        panelResumen.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        configurarTarjeta(lblVentasTitulo, lblVentas);
        configurarTarjeta(lblCostosTitulo, lblCostos);
        configurarTarjeta(lblUtilidadTitulo, lblUtilidad);
        configurarTarjeta(lblMargenTitulo, lblMargen);

        panelResumen.add(crearTarjeta(lblVentasTitulo, lblVentas));
        panelResumen.add(crearTarjeta(lblCostosTitulo, lblCostos));
        panelResumen.add(crearTarjeta(lblUtilidadTitulo, lblUtilidad));
        panelResumen.add(crearTarjeta(lblMargenTitulo, lblMargen));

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
        tablaReportes.setSelectionBackground(new Color(0, 120, 215));
        tablaReportes.setSelectionForeground(Color.WHITE);
        tablaReportes.setGridColor(new Color(215, 215, 215));
        tablaReportes.setShowGrid(true);
        tablaReportes.getTableHeader().setReorderingAllowed(false);
        tablaReportes.getTableHeader().setResizingAllowed(false);

        JScrollPane scrollTabla = new JScrollPane(tablaReportes);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 40, 30, 40));

        panelContenido.add(panelFiltros, BorderLayout.NORTH);
        panelContenido.add(panelResumen, BorderLayout.CENTER);
        panelContenido.add(scrollTabla, BorderLayout.SOUTH);

        panelPrincipal.add(panelCabecera, BorderLayout.NORTH);
        panelPrincipal.add(panelContenido, BorderLayout.CENTER);

        setContentPane(panelPrincipal);
        pack();
    }

    private void configurarBoton(JButton boton, Color colorFondo) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        boton.setOpaque(true);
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

            lblVentas.setText(String.format("%.2f", ind.totalVendido));
            lblCostos.setText(String.format("%.2f", ind.totalCosto));
            lblUtilidad.setText(String.format("%.2f", ind.utilidad));
            lblMargen.setText(String.format("%.2f%%", ind.margen));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar resumen: " + e.getMessage());
        }
    }

    private void cargarResumenPorFecha(String inicio, String fin) {
        try {
            IndicadoresFinancierosService service = new IndicadoresFinancierosService();
            Indicadores ind = service.calcularIndicadoresPorFecha(inicio, fin);

            lblVentas.setText(String.format("%.2f", ind.totalVendido));
            lblCostos.setText(String.format("%.2f", ind.totalCosto));
            lblUtilidad.setText(String.format("%.2f", ind.utilidad));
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
                       .append(" | Utilidad: ")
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

    private void btnVolverActionPerformed() {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ReportesView().setVisible(true);
            }
        });
    }
}