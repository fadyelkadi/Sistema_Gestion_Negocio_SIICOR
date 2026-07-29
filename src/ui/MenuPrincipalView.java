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
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import ui.CustomUIComponents.BarChartPanel;
import ui.CustomUIComponents.PieChartPanel;
import ui.CustomUIComponents.RoundedPanel;

public class MenuPrincipalView extends JFrame {

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JPanel topHeaderPanel;
    
    private final Color COLOR_BG = new Color(235, 235, 235);
    private final Color COLOR_SIDEBAR = Color.WHITE;
    private final Color COLOR_PRIMARY_DARK = new Color(13, 71, 43); 
    private final Color COLOR_TEXT_MUTED = new Color(150, 150, 150);
    private final Color COLOR_TEXT_DARK = new Color(50, 50, 50);

    // Variables for DB Data
    private double totalVentas = 0;
    private double totalCostos = 0;
    private double utilidad = 0;
    private double margen = 0;
    private int[] barData = new int[6];
    private String[] barLabels = new String[6];
    private double[] pieData;
    private String[] pieLabels;
    private Color[] pieColors;
    
    public MenuPrincipalView() {
        loadDataFromDB();
        initComponents();
        // Usar configurarSecundaria para evitar pantalla completa automática
        WindowConfig.configurarSecundaria(this);
        setSize(1200, 800);
        setLocationRelativeTo(null);
    }
    
    private void loadDataFromDB() {
        try (Connection conn = Conexion.conectar()) {
            if (conn != null) {
                ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT " +
                    "COALESCE(SUM(d.cantidad * d.precio_venta_unitario), 0) AS total_vendido, " +
                    "COALESCE(SUM(d.cantidad * d.precio_compra_unitario), 0) AS total_costo, " +
                    "COALESCE(SUM(d.cantidad * (d.precio_venta_unitario - d.precio_compra_unitario)), 0) AS utilidad " +
                    "FROM detalle_venta d " +
                    "JOIN ventas v ON d.id_venta = v.id " +
                    "WHERE MONTH(v.fecha) = MONTH(CURDATE()) AND YEAR(v.fecha) = YEAR(CURDATE())"
                );
                if (rs.next()) {
                    totalVentas = rs.getDouble("total_vendido");
                    totalCostos = rs.getDouble("total_costo");
                    utilidad = rs.getDouble("utilidad");
                    margen = totalVentas > 0 ? (utilidad / totalVentas) * 100.0 : 0.0;
                }
                rs.close();
                
                rs = conn.createStatement().executeQuery(
                    "SELECT MONTH(fecha) as mes, SUM(total) as total FROM ventas " +
                    "WHERE YEAR(fecha) = YEAR(CURDATE()) GROUP BY MONTH(fecha) ORDER BY mes DESC LIMIT 6"
                );
                List<Integer> bData = new ArrayList<>();
                List<String> bLabels = new ArrayList<>();
                String[] meses = {"Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
                while(rs.next()) {
                    bLabels.add(0, meses[rs.getInt("mes") - 1]);
                    bData.add(0, (int)rs.getDouble("total"));
                }
                
                while(bData.size() < 6) {
                    bData.add(0);
                    bLabels.add("-");
                }
                for (int i=0; i<6; i++) {
                    barData[i] = bData.get(i);
                    barLabels[i] = bLabels.get(i);
                }
                
                rs = conn.createStatement().executeQuery(
                    "SELECT p.categoria, SUM(d.cantidad * d.precio_venta_unitario) as total " +
                    "FROM detalle_venta d " +
                    "JOIN ventas v ON d.id_venta = v.id " +
                    "JOIN productos p ON d.id_producto = p.id " +
                    "WHERE DATE(v.fecha) = CURDATE() " +
                    "GROUP BY p.categoria"
                );
                
                List<Double> pData = new ArrayList<>();
                List<String> pLabels = new ArrayList<>();
                while(rs.next()) {
                    pLabels.add(rs.getString("categoria"));
                    pData.add(rs.getDouble("total"));
                }
                if (pData.isEmpty()) {
                    pieData = new double[]{100};
                    pieLabels = new String[]{"Sin ventas"};
                    pieColors = new Color[]{new Color(200, 200, 200)};
                } else {
                    pieData = new double[pData.size()];
                    pieLabels = new String[pData.size()];
                    pieColors = new Color[pData.size()];
                    Color[] palette = {
                        new Color(0, 181, 75), new Color(40, 140, 85), 
                        new Color(25, 110, 65), new Color(10, 150, 90), 
                        new Color(80, 200, 120)
                    };
                    for(int i=0; i<pData.size(); i++) {
                        pieData[i] = pData.get(i);
                        pieLabels[i] = pLabels.get(i);
                        pieColors[i] = palette[i % palette.length];
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            barData = new int[]{10, 20, 30, 40, 50, 60};
            barLabels = new String[]{"1", "2", "3", "4", "5", "6"};
            pieData = new double[]{100};
            pieLabels = new String[]{"Sin ventas"};
            pieColors = new Color[]{Color.GRAY};
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);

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

        sidebarPanel.add(createSidebarButton("Dashboard", IconDrawer.IconType.DASHBOARD, true, null));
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
            sidebarPanel.add(createSidebarButton("Auditoría", IconDrawer.IconType.AUDITORIA, false, e -> navigate(new AuditoriaView())));
        }



        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(createSidebarButton("Cerrar Sesión", IconDrawer.IconType.LOGOUT, false, e -> logout()));

        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BorderLayout(20, 20));
        mainContentPanel.setBackground(COLOR_BG);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        topHeaderPanel = new JPanel(new BorderLayout());
        topHeaderPanel.setOpaque(false);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Panel de Control");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(COLOR_TEXT_DARK);
        
        String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy"));
        JLabel lblDate = new JLabel(fechaHoy.substring(0, 1).toUpperCase() + fechaHoy.substring(1));
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDate.setForeground(COLOR_TEXT_MUTED);
        titlePanel.add(lblTitle);
        titlePanel.add(lblDate);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setOpaque(false);
        String usrName = util.Session.getUsuarioLogueado();
        JLabel lblUser = new JLabel(usrName.substring(0, 1).toUpperCase() + usrName.substring(1).toLowerCase(), IconDrawer.getIcon(IconDrawer.IconType.USUARIOS, 16, 16, COLOR_TEXT_DARK), SwingConstants.RIGHT);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(COLOR_TEXT_DARK);
        userPanel.add(lblUser);

        topHeaderPanel.add(titlePanel, BorderLayout.WEST);
        topHeaderPanel.add(userPanel, BorderLayout.EAST);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(0, 120));

        cardsPanel.add(createMetricCard("Ventas Totales", String.format("$%.2f", totalVentas), COLOR_PRIMARY_DARK, Color.WHITE, true, IconDrawer.IconType.MONEY));
        cardsPanel.add(createMetricCard("Costos Totales", String.format("$%.2f", totalCostos), Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.BOX));
        cardsPanel.add(createMetricCard("Utilidad", String.format("$%.2f", utilidad), Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.MONEY));
        cardsPanel.add(createMetricCard("Margen", String.format("%.2f%%", margen), Color.WHITE, COLOR_TEXT_DARK, false, IconDrawer.IconType.INDICADORES));

        JPanel chartsPanel = new JPanel(new BorderLayout(20, 0));
        chartsPanel.setOpaque(false);

        RoundedPanel barChartContainer = new RoundedPanel(20, Color.WHITE);
        barChartContainer.setLayout(new BorderLayout(10, 10));
        barChartContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblBarTitle = new JLabel("Ventas Mensuales");
        lblBarTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        barChartContainer.add(lblBarTitle, BorderLayout.NORTH);

        BarChartPanel barChart = new BarChartPanel(barData, barLabels, COLOR_PRIMARY_DARK);
        barChartContainer.add(barChart, BorderLayout.CENTER);

        RoundedPanel pieChartContainer = new RoundedPanel(20, COLOR_PRIMARY_DARK); 
        pieChartContainer.setLayout(new BorderLayout(10, 10));
        pieChartContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pieChartContainer.setPreferredSize(new Dimension(300, 0));
        
        JLabel lblPieTitle = new JLabel("Ventas del Día (Cat)");
        lblPieTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPieTitle.setForeground(Color.WHITE);
        pieChartContainer.add(lblPieTitle, BorderLayout.NORTH);
        
        PieChartPanel pieChart = new PieChartPanel(pieData, pieLabels, pieColors);
        pieChartContainer.add(pieChart, BorderLayout.CENTER);

        chartsPanel.add(barChartContainer, BorderLayout.CENTER);
        chartsPanel.add(pieChartContainer, BorderLayout.EAST);

        JPanel dashboardBody = new JPanel(new BorderLayout(0, 20));
        dashboardBody.setOpaque(false);
        
        dashboardBody.add(cardsPanel, BorderLayout.NORTH);
        dashboardBody.add(chartsPanel, BorderLayout.CENTER);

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

    private RoundedPanel createMetricCard(String title, String value, Color bgColor, Color fgColor, boolean invertedBadge, IconDrawer.IconType iconType) {
        RoundedPanel card = new RoundedPanel(20, bgColor);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        
        RoundedPanel iconPanel = new RoundedPanel(10, invertedBadge ? new Color(255,255,255,50) : new Color(235,235,235));
        iconPanel.setPreferredSize(new Dimension(40, 40));
        iconPanel.setMaximumSize(new Dimension(40, 40));
        iconPanel.setLayout(new BorderLayout());
        
        JLabel lblIcon = new JLabel();
        lblIcon.setIcon(IconDrawer.getIcon(iconType, 20, 20, fgColor));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        iconPanel.add(lblIcon, BorderLayout.CENTER);
        
        topRow.add(iconPanel, BorderLayout.WEST);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(fgColor == Color.WHITE ? new Color(220, 220, 220) : COLOR_TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(fgColor);

        card.add(topRow);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblValue);

        return card;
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

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new MenuPrincipalView().setVisible(true));
    }
}
