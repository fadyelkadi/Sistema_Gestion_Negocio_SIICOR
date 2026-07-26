package ui;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class WindowConfig {


private WindowConfig() {
}

public static void configurarPrincipal(JFrame frame) {
    configurar(frame, true);
}

public static void configurarSecundaria(JFrame frame) {
    configurar(frame, false);
}

private static void configurar(JFrame frame, boolean maximizar) {
    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    frame.setMinimumSize(new Dimension(1200, 700));
    frame.pack();
    frame.setLocationRelativeTo(null);

    if (maximizar) {
        SwingUtilities.invokeLater(() ->
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH)
        );
    }
}


}

