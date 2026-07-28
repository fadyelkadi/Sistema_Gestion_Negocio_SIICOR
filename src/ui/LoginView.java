package ui;

import database.Conexion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginView extends JFrame {

private JPanel panelPrincipal;
private JPanel panelCabecera;
private JPanel panelContenido;
private JPanel panelFormulario;
private JPanel panelBoton;

private JLabel lblTitulo;
private JLabel lblSubtitulo;
private JLabel lblUsuario;
private JLabel lblClave;

private JTextField txtUsuario;
private JPasswordField txtPassword;

private JButton btnIniciarSesion;

public LoginView() {
    initComponents();
    WindowConfig.configurarSecundaria(this);
}

@SuppressWarnings("unchecked")
private void initComponents() {

    panelPrincipal = new JPanel(new BorderLayout());
    panelCabecera = new JPanel(new BorderLayout());
    panelContenido = new JPanel(new BorderLayout());
    panelFormulario = new JPanel();
    panelBoton = new JPanel();

    lblTitulo = new JLabel("SIICOR", SwingConstants.CENTER);
    lblSubtitulo = new JLabel("Inicio de sesión", SwingConstants.CENTER);
    lblUsuario = new JLabel("USUARIO");
    lblClave = new JLabel("CONTRASEÑA");

    txtUsuario = new JTextField();
    txtPassword = new JPasswordField();

    btnIniciarSesion = new JButton("Ingresar");

    setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

    panelPrincipal.setBackground(new Color(240, 242, 245));

    panelCabecera.setBackground(new Color(25, 30, 36));
    panelCabecera.setBorder(BorderFactory.createEmptyBorder(28, 20, 28, 20));

    lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 30));
    lblTitulo.setForeground(Color.WHITE);

    lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    lblSubtitulo.setForeground(new Color(220, 220, 220));

    JPanel headerTextos = new JPanel();
    headerTextos.setOpaque(false);
    headerTextos.setLayout(new javax.swing.BoxLayout(headerTextos, javax.swing.BoxLayout.Y_AXIS));
    headerTextos.add(lblTitulo);
    headerTextos.add(lblSubtitulo);

    panelCabecera.add(headerTextos, BorderLayout.CENTER);

    panelContenido.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
    panelContenido.setOpaque(false);

    panelFormulario.setOpaque(false);
    panelFormulario.setLayout(new javax.swing.BoxLayout(panelFormulario, javax.swing.BoxLayout.Y_AXIS));

    lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblClave.setFont(new Font("Segoe UI", Font.BOLD, 13));

    txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    btnIniciarSesion.setFont(new Font("Segoe UI", Font.BOLD, 16));
    btnIniciarSesion.setBackground(new Color(33, 150, 243));
    btnIniciarSesion.setForeground(Color.WHITE);
    btnIniciarSesion.setFocusPainted(false);
    btnIniciarSesion.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
    btnIniciarSesion.setOpaque(true);
    btnIniciarSesion.setPreferredSize(new Dimension(150, 46));
    btnIniciarSesion.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            btnIniciarSesionActionPerformed(evt);
        }
    });

    panelFormulario.add(lblUsuario);
    panelFormulario.add(javax.swing.Box.createVerticalStrut(6));
    panelFormulario.add(txtUsuario);
    panelFormulario.add(javax.swing.Box.createVerticalStrut(18));
    panelFormulario.add(lblClave);
    panelFormulario.add(javax.swing.Box.createVerticalStrut(6));
    panelFormulario.add(txtPassword);
    panelFormulario.add(javax.swing.Box.createVerticalStrut(26));

    panelBoton.setOpaque(false);
    panelBoton.add(btnIniciarSesion);

    panelFormulario.add(panelBoton);

    JPanel formContainer = new JPanel(new BorderLayout());
    formContainer.setOpaque(false);
    formContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 225, 225)),
            BorderFactory.createEmptyBorder(28, 28, 28, 28)
    ));
    formContainer.setBackground(Color.WHITE);
    formContainer.add(panelFormulario, BorderLayout.CENTER);

    panelContenido.add(formContainer, BorderLayout.CENTER);

    panelPrincipal.add(panelCabecera, BorderLayout.NORTH);
    panelPrincipal.add(panelContenido, BorderLayout.CENTER);

    setContentPane(panelPrincipal);
    pack();
}

private void btnIniciarSesionActionPerformed(java.awt.event.ActionEvent evt) {

    String usuario = txtUsuario.getText().trim();
    String pass = new String(txtPassword.getPassword()).trim();

    if (usuario.isEmpty() || pass.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Por favor complete todos los campos.",
            "Campos vacíos",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    String sql = "SELECT * FROM usuarios WHERE usuario = ? AND clave = ? AND estado = 'ACTIVO'";

    try (Connection conn = Conexion.conectar()) {

        if (conn == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo establecer conexión con la base de datos.",
                "Error Crítico",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuario);
            pstmt.setString(2, pass);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    MenuPrincipalView menuPrincipal = new MenuPrincipalView();
                    menuPrincipal.setLocationRelativeTo(null);
                    menuPrincipal.setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Usuario, contraseña incorrectos o usuario inactivo",
                        "Error de Login",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Error al consultar la base de datos: " + e.getMessage(),
            "Error de Base de Datos",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

public static void main(String args[]) {
    java.awt.EventQueue.invokeLater(new Runnable() {
        public void run() {
            new LoginView().setVisible(true);
        }
    });
}

}
