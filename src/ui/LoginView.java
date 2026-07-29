package ui;

import database.Conexion;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;

public class LoginView extends JFrame {

    private JPanel panelPrincipal;
    private JPanel panelIzquierdo;
    private JPanel panelDerecho;

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIniciarSesion;

    public LoginView() {
        initComponents();
        WindowConfig.configurarSecundaria(this);
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("SIICOR - Login");
        setSize(1280, 720);

        panelPrincipal = new JPanel(new GridLayout(1, 2));

        // --- PANEL IZQUIERDO (Imagen) ---
        panelIzquierdo = new JPanel(new BorderLayout()) {
            private Image bgImage;
            {
                try {
                    // Cargamos la imagen solicitada
                    bgImage = new ImageIcon("media/Gemini_Generated_Image_f87k5lf87k5lf87k.png").getImage();
                } catch (Exception e) {
                    System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
                }
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Dibujamos la imagen escalada para que ocupe todo el panel izquierdo
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        panelIzquierdo.setBackground(Color.DARK_GRAY);

        // Logotipo "SIICOR" en la esquina superior izquierda
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 40));
        logoPanel.setOpaque(false);
        JLabel lblLogo = new JLabel("SIICOR");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(Color.WHITE);
        logoPanel.add(lblLogo);
        panelIzquierdo.add(logoPanel, BorderLayout.NORTH);

        // --- PANEL DERECHO (Formulario) ---
        panelDerecho = new JPanel(new GridBagLayout());
        panelDerecho.setBackground(Color.WHITE);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setPreferredSize(new Dimension(360, 480));
        formPanel.setMaximumSize(new Dimension(360, 480));

        // Títulos
        JLabel lblTitulo = new JLabel("Bienvenido a SIICOR!");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(new Color(25, 30, 36));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblSubtitulo = new JLabel("Inicia sesión en tu cuenta");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(150, 150, 150));
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Campo Usuario
        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(100, 100, 100));
        lblUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtUsuario.setMaximumSize(new Dimension(360, 45));
        txtUsuario.setPreferredSize(new Dimension(360, 45));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        txtUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Campo Contraseña
        JLabel lblClave = new JLabel("Contraseña");
        lblClave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblClave.setForeground(new Color(100, 100, 100));
        lblClave.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtPassword.setMaximumSize(new Dimension(360, 45));
        txtPassword.setPreferredSize(new Dimension(360, 45));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Botón Ingresar
        btnIniciarSesion = new JButton("Ingresar");
        btnIniciarSesion.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnIniciarSesion.setBackground(new Color(20, 20, 20)); // Casi negro
        btnIniciarSesion.setForeground(Color.WHITE);
        btnIniciarSesion.setFocusPainted(false);
        btnIniciarSesion.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnIniciarSesion.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnIniciarSesion.setMaximumSize(new Dimension(360, 50));
        btnIniciarSesion.setPreferredSize(new Dimension(360, 50));
        btnIniciarSesion.setOpaque(true);
        btnIniciarSesion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIniciarSesion.addActionListener(this::btnIniciarSesionActionPerformed);



        // Añadir elementos al formulario con márgenes
        formPanel.add(lblTitulo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(lblSubtitulo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        
        formPanel.add(lblUsuario);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(txtUsuario);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        formPanel.add(lblClave);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(txtPassword);
        formPanel.add(Box.createRigidArea(new Dimension(0, 45)));
        
        formPanel.add(btnIniciarSesion);
        formPanel.add(Box.createRigidArea(new Dimension(0, 35)));
        


        // Posicionar el formPanel en el centro del panelDerecho
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panelDerecho.add(formPanel, gbc);

        // Añadir paneles al frame
        panelPrincipal.add(panelIzquierdo);
        panelPrincipal.add(panelDerecho);

        setContentPane(panelPrincipal);
        getRootPane().setDefaultButton(btnIniciarSesion);
        pack();
    }

    private void btnIniciarSesionActionPerformed(ActionEvent evt) {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (usuario.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND clave = ? AND estado = 'ACTIVO'";

        try (Connection conn = Conexion.conectar()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "No se pudo establecer conexión con la base de datos.", "Error Crítico", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, usuario);
                pstmt.setString(2, pass);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String rol = rs.getString("rol");
                        util.Session.setUsuarioLogueado(usuario);
                        util.Session.setRolLogueado(rol);
                        MenuPrincipalView menuPrincipal = new MenuPrincipalView();
                        menuPrincipal.setLocationRelativeTo(null);
                        menuPrincipal.setVisible(true);
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Usuario, contraseña incorrectos o usuario inactivo", "Error de Login", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar la base de datos: " + e.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            new LoginView().setVisible(true);
        });
    }
}
