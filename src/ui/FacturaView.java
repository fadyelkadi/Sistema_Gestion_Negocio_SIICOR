package ui;

import javax.swing.*;

public class FacturaView extends JFrame {

    public FacturaView(String factura) {
        setTitle("Factura");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);

        JTextArea area = new JTextArea();
        area.setText(factura);
        area.setEditable(false);
        area.setCaretPosition(0);

        add(new JScrollPane(area));
    }
}