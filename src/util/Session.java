package util;

public class Session {
    private static String usuarioLogueado = "sistema";
    private static String rolLogueado = "OPERADOR"; // Valor por defecto

    public static String getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public static void setUsuarioLogueado(String usuario) {
        usuarioLogueado = usuario;
    }

    public static String getRolLogueado() {
        return rolLogueado;
    }

    public static void setRolLogueado(String rol) {
        rolLogueado = rol;
    }
}
