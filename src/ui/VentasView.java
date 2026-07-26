package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import services.LoteService;
import services.FallaService;

public class VentasView extends JFrame {

    private JPanel panelPrincipal;
    private JPanel panelCabecera;
    private JPanel panelContenido;
    private JPanel panelIzquierdo;
    private JPanel panelDerecho;
    private JPanel panelBotones;

    private JLabel lblTitulo;
    private JLabel lblSubtitulo;

    private JLabel lblProducto;
    private JLabel lblCantidad;
    private JLabel lblTotal;

    private JComboBox<String> cbProductos;
    private JTextField txtCantidad;

    private JButton btnAgregar;
    private JButton btnQuitar;
    private JButton btnVender;
    private JButton btnVolver;

    private JTable tablaVenta;
    private JScrollPane scrollTabla;

    public VentasView() {
        initComponents();
        WindowConfig.configurarPrincipal(this);
        configurarTabla();
        cargarProductos();
        calcularTotal();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        panelPrincipal = new JPanel(new BorderLayout());
        panelCabecera = new JPanel(new BorderLayout());
        panelContenido = new JPanel(new BorderLayout());
        panelIzquierdo = new JPanel();
        panelDerecho = new JPanel(new BorderLayout());
        panelBotones = new JPanel();

        lblTitulo = new JLabel("SIICOR - Ventas", SwingConstants.LEFT);
        lblSubtitulo = new JLabel("Registro de ventas, PEPS y facturación", SwingConstants.LEFT);

        lblProducto = new JLabel("PRODUCTO");
        lblCantidad = new JLabel("CANTIDAD");
        lblTotal = new JLabel("Total: 0");

        cbProductos = new JComboBox<>();
        txtCantidad = new JTextField();

        btnAgregar = new JButton("Agregar");
        btnQuitar = new JButton("Quitar");
        btnVender = new JButton("Vender");
        btnVolver = new JButton("Volver");

        tablaVenta = new JTable();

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
        headerTextos.setLayout(new BoxLayout(headerTextos, BoxLayout.Y_AXIS));
        headerTextos.add(lblTitulo);
        headerTextos.add(lblSubtitulo);

        panelCabecera.add(btnVolver, BorderLayout.WEST);
        panelCabecera.add(headerTextos, BorderLayout.CENTER);

        panelIzquierdo.setBackground(new Color(240, 242, 245));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));

        lblProducto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCantidad.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));

        cbProductos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbProductos.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtCantidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtCantidad.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        configurarBoton(btnAgregar, new Color(33, 150, 243));
        configurarBoton(btnQuitar, new Color(198, 40, 40));
        configurarBoton(btnVender, new Color(0, 121, 107));
        configurarBoton(btnVolver, new Color(52, 58, 64));

        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        btnQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarActionPerformed(evt);
            }
        });

        btnVender.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVenderActionPerformed(evt);
            }
        });

        btnVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVolverActionPerformed(evt);
            }
        });

        panelBotones.setOpaque(false);
        panelBotones.setLayout(new java.awt.GridLayout(2, 2, 12, 12));
        panelBotones.add(btnAgregar);
        panelBotones.add(btnQuitar);
        panelBotones.add(btnVender);
        panelBotones.add(btnVolver);

        panelIzquierdo.add(lblProducto);
        panelIzquierdo.add(Box.createVerticalStrut(6));
        panelIzquierdo.add(cbProductos);
        panelIzquierdo.add(Box.createVerticalStrut(16));
        panelIzquierdo.add(lblCantidad);
        panelIzquierdo.add(Box.createVerticalStrut(6));
        panelIzquierdo.add(txtCantidad);
        panelIzquierdo.add(Box.createVerticalStrut(24));
        panelIzquierdo.add(panelBotones);
        panelIzquierdo.add(Box.createVerticalStrut(24));
        panelIzquierdo.add(lblTotal);

        panelDerecho.setBackground(new Color(240, 242, 245));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));

        tablaVenta.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Nombre", "Precio", "Cantidad", "Subtotal"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        scrollTabla = new JScrollPane(tablaVenta);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        panelContenido.add(panelIzquierdo, BorderLayout.WEST);
        panelContenido.add(panelDerecho, BorderLayout.CENTER);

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
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    private void configurarTabla() {
        tablaVenta.setRowHeight(28);
        tablaVenta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVenta.setSelectionBackground(new Color(0, 120, 215));
        tablaVenta.setSelectionForeground(Color.WHITE);
        tablaVenta.setGridColor(new Color(215, 215, 215));
        tablaVenta.setShowGrid(true);
        tablaVenta.getTableHeader().setReorderingAllowed(false);
        tablaVenta.getTableHeader().setResizingAllowed(false);

        tablaVenta.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaVenta.getColumnModel().getColumn(1).setPreferredWidth(240);
        tablaVenta.getColumnModel().getColumn(2).setPreferredWidth(120);
        tablaVenta.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaVenta.getColumnModel().getColumn(4).setPreferredWidth(120);

        tablaVenta.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                return c;
            }
        });
    }

    private void cargarProductos() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = Conexion.conectar();
            String sql = "SELECT id, nombre FROM productos ORDER BY nombre ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
            while (rs.next()) {
                modelo.addElement(rs.getInt("id") + " - " + rs.getString("nombre"));
            }

            cbProductos.setModel(modelo);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar productos: " + e.getMessage());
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

    private void calcularTotal() {
        double total = 0;
        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();

        for (int i = 0; i < modelo.getRowCount(); i++) {
            total += Double.parseDouble(modelo.getValueAt(i, 4).toString());
        }

        lblTotal.setText("Total: " + String.format("%.2f", total));
    }

    private double obtenerTotal() {
        double total = 0;
        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();

        for (int i = 0; i < modelo.getRowCount(); i++) {
            total += Double.parseDouble(modelo.getValueAt(i, 4).toString());
        }

        return total;
    }

    private String generarFactura() {
        StringBuilder sb = new StringBuilder();

        sb.append("=========== FACTURA ===========\n");
        sb.append("            SIICOR\n");
        sb.append("Fecha: ").append(java.time.LocalDateTime.now()).append("\n");
        sb.append("--------------------------------\n");

        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
        double total = 0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            String nombre = modelo.getValueAt(i, 1).toString();
            int cantidad = Integer.parseInt(modelo.getValueAt(i, 3).toString());
            double subtotal = Double.parseDouble(modelo.getValueAt(i, 4).toString());

            total += subtotal;

            sb.append(nombre)
              .append("  x").append(cantidad)
              .append("  = ").append(String.format("%.2f", subtotal))
              .append("\n");
        }

        sb.append("--------------------------------\n");
        sb.append("TOTAL: ").append(String.format("%.2f", total)).append("\n");
        sb.append("================================\n");

        return sb.toString();
    }

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {
        if (cbProductos.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        if (txtCantidad.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese cantidad");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida");
            return;
        }

        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String item = cbProductos.getSelectedItem().toString();
            int id = Integer.parseInt(item.split(" - ")[0]);

            conn = Conexion.conectar();
            String sql = "SELECT id, nombre, precio, stock FROM productos WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "El producto no existe");
                return;
            }

            String nombre = rs.getString("nombre");
            double precioVenta = rs.getDouble("precio");
            int stock = rs.getInt("stock");

            DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
            boolean existe = false;

            for (int i = 0; i < modelo.getRowCount(); i++) {
                int idTabla = Integer.parseInt(modelo.getValueAt(i, 0).toString());

                if (idTabla == id) {
                    int cantidadActual = Integer.parseInt(modelo.getValueAt(i, 3).toString());
                    int nuevaCantidad = cantidadActual + cantidad;

                    if (nuevaCantidad > stock) {
                        JOptionPane.showMessageDialog(this, "Stock insuficiente");
                        FallaService.registrar(
                            "Stock insuficiente acumulado | ID: " + id +
                            " | Intento: " + nuevaCantidad +
                            " | Stock: " + stock
                        );
                        return;
                    }

                    modelo.setValueAt(nuevaCantidad, i, 3);
                    modelo.setValueAt(precioVenta * nuevaCantidad, i, 4);
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                if (cantidad > stock) {
                    JOptionPane.showMessageDialog(this, "Stock insuficiente");
                    FallaService.registrar(
                        "Stock insuficiente nuevo | ID: " + id +
                        " | Cantidad: " + cantidad +
                        " | Stock: " + stock
                    );
                    return;
                }

                modelo.addRow(new Object[]{id, nombre, precioVenta, cantidad, precioVenta * cantidad});
            }

            calcularTotal();
            txtCantidad.setText("");

        } catch (Exception e) {
            FallaService.registrar("Error en agregar producto: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al agregar producto: " + e.getMessage());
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

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {
        int fila = tablaVenta.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();
        modelo.removeRow(fila);
        calcularTotal();
    }

    private void btnVenderActionPerformed(java.awt.event.ActionEvent evt) {
        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();

        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos en la venta");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this, "¿Confirmar venta?", "Venta", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) return;

        Connection conn = null;
        PreparedStatement psVenta = null;
        ResultSet rsVenta = null;

        try {
            conn = Conexion.conectar();
            conn.setAutoCommit(false);

            String sqlVenta = "INSERT INTO ventas(fecha, total) VALUES (NOW(), ?)";
            psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);

            double total = obtenerTotal();
            psVenta.setDouble(1, total);
            psVenta.executeUpdate();

            rsVenta = psVenta.getGeneratedKeys();
            if (!rsVenta.next()) {
                throw new Exception("No se pudo obtener el ID de la venta");
            }

            int idVenta = rsVenta.getInt(1);
            LoteService loteService = new LoteService();

            for (int i = 0; i < modelo.getRowCount(); i++) {
                int idProducto = Integer.parseInt(modelo.getValueAt(i, 0).toString());
                int cantidad = Integer.parseInt(modelo.getValueAt(i, 3).toString());
                double precioVentaUnitario = Double.parseDouble(modelo.getValueAt(i, 2).toString());

                loteService.registrarVentaPEPS(
                    conn,
                    idVenta,
                    idProducto,
                    cantidad,
                    precioVentaUnitario,
                    "sistema"
                );
            }

            conn.commit();

            JOptionPane.showMessageDialog(this, "Venta realizada correctamente");

            String factura = generarFactura();
            FacturaView f = new FacturaView(factura);
            f.setLocationRelativeTo(null);
            f.setVisible(true);

            modelo.setRowCount(0);
            lblTotal.setText("Total: 0.00");

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            JOptionPane.showMessageDialog(this, "Error en la venta: " + e.getMessage());
            FallaService.registrar("VENTA FALLIDA → " + e.getMessage());

        } finally {
            try {
                if (rsVenta != null) rsVenta.close();
                if (psVenta != null) psVenta.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {
        MenuPrincipalView menu = new MenuPrincipalView();
        menu.setLocationRelativeTo(null);
        menu.setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentasView().setVisible(true));
    }

}