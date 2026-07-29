package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

public class IconDrawer {

    public enum IconType {
        DASHBOARD, INVENTARIO, VENTAS, USUARIOS, REPORTES, FALLAS, ALERTAS, INDICADORES, AUDITORIA,
        CHART_BAR, MONEY, ALERT_CIRCLE, BOX, LOGOUT
    }

    public static Icon getIcon(IconType type, int width, int height, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                
                int padding = 4;
                int w = width - padding * 2;
                int h = height - padding * 2;
                int px = x + padding;
                int py = y + padding;

                switch (type) {
                    case DASHBOARD:
                        g2.fillRect(px, py, w/2 - 2, h/2 - 2);
                        g2.fillRect(px + w/2 + 2, py, w/2 - 2, h/2 - 2);
                        g2.fillRect(px, py + h/2 + 2, w/2 - 2, h/2 - 2);
                        g2.fillRect(px + w/2 + 2, py + h/2 + 2, w/2 - 2, h/2 - 2);
                        break;
                    case INVENTARIO:
                    case BOX:
                        g2.drawRect(px, py, w, h);
                        g2.drawLine(px, py + h/2, px + w, py + h/2);
                        break;
                    case VENTAS:
                    case MONEY:
                        g2.drawOval(px, py, w, h);
                        g2.drawString("$", px + w/2 - 4, py + h/2 + 5);
                        break;
                    case USUARIOS:
                        g2.drawOval(px + w/4, py, w/2, h/2);
                        g2.drawArc(px, py + h/2, w, h, 0, 180);
                        break;
                    case REPORTES:
                        g2.drawRect(px, py, w, h);
                        g2.drawLine(px + 3, py + 4, px + w - 3, py + 4);
                        g2.drawLine(px + 3, py + 8, px + w - 3, py + 8);
                        g2.drawLine(px + 3, py + 12, px + w/2, py + 12);
                        break;
                    case FALLAS:
                        g2.drawPolygon(new int[]{px + w/2, px, px + w}, new int[]{py, py + h, py + h}, 3);
                        g2.drawString("!", px + w/2 - 2, py + h - 2);
                        break;
                    case ALERTAS:
                    case ALERT_CIRCLE:
                        g2.drawOval(px, py, w, h);
                        g2.fillOval(px + w/2 - 1, py + h/4, 2, h/3);
                        g2.fillOval(px + w/2 - 1, py + h - 6, 2, 2);
                        break;
                    case INDICADORES:
                    case CHART_BAR:
                        g2.fillRect(px, py + h - h/3, w/3 - 1, h/3);
                        g2.fillRect(px + w/3 + 1, py + h/3, w/3 - 1, h - h/3);
                        g2.fillRect(px + 2*(w/3) + 2, py, w/3 - 1, h);
                        break;
                    case AUDITORIA:
                        g2.drawOval(px, py, w - 4, h - 4);
                        g2.drawLine(px + w - 4, py + h - 4, px + w, py + h);
                        break;
                    case LOGOUT:
                        g2.drawRect(px, py, w - 6, h);
                        g2.drawLine(px + w - 8, py + h/2, px + w, py + h/2);
                        g2.drawLine(px + w - 4, py + h/2 - 4, px + w, py + h/2);
                        g2.drawLine(px + w - 4, py + h/2 + 4, px + w, py + h/2);
                        break;
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return width; }
            @Override
            public int getIconHeight() { return height; }
        };
    }
}
