package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class CustomUIComponents {

    // Panel con bordes redondeados
    public static class RoundedPanel extends JPanel {
        private int cornerRadius = 15;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            g2.dispose();
        }
    }

    // Panel de Gráfico de Barras Simple
    public static class BarChartPanel extends JPanel {
        private int[] values;
        private String[] labels;
        private Color barColor;

        public BarChartPanel(int[] values, String[] labels, Color barColor) {
            this.values = values;
            this.labels = labels;
            this.barColor = barColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (values == null || values.length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 40;
            int labelPadding = 25;

            int maxScore = 0;
            for (int score : values) {
                maxScore = Math.max(maxScore, score);
            }
            if (maxScore == 0) maxScore = 1;

            double scale = (double)(height - 2 * padding - labelPadding) / maxScore;
            int barWidth = (width - (2 * padding)) / values.length - 15;

            g2.setColor(new Color(230, 230, 230));
            // Dibujar lineas de fondo
            for (int i = 0; i <= 4; i++) {
                int y = padding + i * ((height - padding * 2 - labelPadding) / 4);
                g2.drawLine(padding, y, width - padding, y);
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            FontMetrics metrics = g2.getFontMetrics();

            for (int i = 0; i < values.length; i++) {
                int x = padding + (i * (barWidth + 15)) + 5;
                int y = height - padding - labelPadding - (int)(values[i] * scale);
                int barHeight = (int)(values[i] * scale);

                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10);

                // Dibujar valor de ventas sobre la barra
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.setColor(Color.DARK_GRAY);
                String valStr = "$" + values[i];
                int valWidth = g2.getFontMetrics().stringWidth(valStr);
                g2.drawString(valStr, x + (barWidth - valWidth) / 2, y - 5);

                // Etiqueta (Mes)
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String label = labels[i];
                int labelWidth = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, x + (barWidth - labelWidth) / 2, height - padding);
            }

            g2.dispose();
        }
    }

    // Panel de Gráfico Circular (Pie Chart) con Leyenda e Interactividad
    public static class PieChartPanel extends JPanel {
        private double[] values;
        private String[] labels;
        private Color[] colors;
        private int hoveredIndex = -1;
        
        private final PieDrawingPanel drawingPanel;
        private JPanel legendPanel;

        public PieChartPanel(double[] values, String[] labels, Color[] colors) {
            this.values = values;
            this.labels = labels;
            this.colors = colors;
            
            setLayout(new BorderLayout(0, 10));
            setOpaque(false);
            
            drawingPanel = new PieDrawingPanel();
            add(drawingPanel, BorderLayout.CENTER);
            
            createLegend();
        }
        
        private void createLegend() {
            legendPanel = new JPanel();
            legendPanel.setOpaque(false);
            legendPanel.setLayout(new BoxLayout(legendPanel, BoxLayout.Y_AXIS));
            
            double total = 0;
            if (values != null) {
                for (double v : values) total += v;
            }
            
            if (values == null || labels == null || values.length == 0 || (values.length == 1 && values[0] == 100 && labels[0].equals("Sin ventas"))) {
                JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                item.setOpaque(false);
                JLabel text = new JLabel("Sin ventas hoy");
                text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                text.setForeground(Color.WHITE);
                item.add(text);
                legendPanel.add(item);
                add(legendPanel, BorderLayout.SOUTH);
                return;
            }
            
            for (int i = 0; i < values.length; i++) {
                final int idx = i;
                if (labels[i] == null || labels[i].isEmpty()) continue;
                
                JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                item.setOpaque(false);
                
                // Color dot
                JLabel dot = new JLabel("●");
                dot.setFont(new Font("Segoe UI", Font.BOLD, 14));
                dot.setForeground(colors[i % colors.length]);
                
                // Text
                double pct = total > 0 ? (values[i] / total) * 100 : 0;
                JLabel text = new JLabel(String.format("%s (%.1f%%)", labels[i], pct));
                text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                text.setForeground(Color.WHITE);
                
                item.add(dot);
                item.add(text);
                
                // Mouse hover on legend items
                item.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hoveredIndex = idx;
                        drawingPanel.repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hoveredIndex = -1;
                        drawingPanel.repaint();
                    }
                });
                
                legendPanel.add(item);
            }
            add(legendPanel, BorderLayout.SOUTH);
        }
        
        private class PieDrawingPanel extends JPanel {
            public PieDrawingPanel() {
                setOpaque(false);
                
                MouseAdapter ma = new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        if (values == null || values.length == 0) return;
                        
                        int width = getWidth();
                        int height = getHeight();
                        int diameter = Math.min(width, height) - 40;
                        int x = (width - diameter) / 2;
                        int y = (height - diameter) / 2;
                        
                        double total = 0;
                        for (double v : values) total += v;
                        
                        double startAngle = 90;
                        int newHover = -1;
                        for (int i = 0; i < values.length; i++) {
                            double arcAngle = (values[i] / total) * 360;
                            Arc2D.Double arc = new Arc2D.Double(x, y, diameter, diameter, startAngle, arcAngle, Arc2D.PIE);
                            if (arc.contains(e.getX(), e.getY())) {
                                newHover = i;
                                break;
                            }
                            startAngle += arcAngle;
                        }
                        
                        if (newHover != hoveredIndex) {
                            hoveredIndex = newHover;
                            repaint();
                        }
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hoveredIndex = -1;
                        repaint();
                    }
                };
                addMouseMotionListener(ma);
                addMouseListener(ma);
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (values == null || values.length == 0) return;
                
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                int diameter = Math.min(width, height) - 40;
                int x = (width - diameter) / 2;
                int y = (height - diameter) / 2;
                
                double total = 0;
                for (double v : values) total += v;
                
                double startAngle = 90;
                for (int i = 0; i < values.length; i++) {
                    double arcAngle = (values[i] / total) * 360;
                    
                    double dx = 0;
                    double dy = 0;
                    if (i == hoveredIndex) {
                        double middleAngle = startAngle + arcAngle / 2;
                        double rad = Math.toRadians(middleAngle);
                        double shift = 10; 
                        dx = shift * Math.cos(rad);
                        dy = -shift * Math.sin(rad); 
                    }
                    
                    g2.setColor(colors[i % colors.length]);
                    Arc2D.Double arc = new Arc2D.Double(x + dx, y + dy, diameter, diameter, startAngle, arcAngle, Arc2D.PIE);
                    g2.fill(arc);
                    
                    g2.setColor(new Color(255, 255, 255, 150));
                    g2.draw(arc);
                    
                    startAngle += arcAngle;
                }
                
                g2.dispose();
            }
        }
    }

    // Simple Date Picker Dialog
    public static class DatePicker {
        private int month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH);
        private int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        private JLabel l = new JLabel("", JLabel.CENTER);
        private String day = "";
        private javax.swing.JDialog d;
        private javax.swing.JButton[] button = new javax.swing.JButton[49];

        public DatePicker(java.awt.Window parent) {
            d = new javax.swing.JDialog(parent, "Seleccionar Fecha", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            String[] header = { "Do", "Lu", "Ma", "Mi", "Ju", "Vi", "Sa" };
            JPanel p1 = new JPanel(new java.awt.GridLayout(7, 7));
            p1.setPreferredSize(new java.awt.Dimension(430, 200));

            for (int x = 0; x < button.length; x++) {
                final int selection = x;
                button[x] = new javax.swing.JButton();
                button[x].setFocusPainted(false);
                button[x].setBackground(Color.white);
                if (x > 6) {
                    button[x].addActionListener(new java.awt.event.ActionListener() {
                        public void actionPerformed(java.awt.event.ActionEvent ae) {
                            day = button[selection].getActionCommand();
                            d.dispose();
                        }
                    });
                }
                if (x < 7) {
                    button[x].setText(header[x]);
                    button[x].setForeground(Color.blue);
                    button[x].setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    button[x].setFont(new Font("Segoe UI", Font.PLAIN, 12));
                }
                p1.add(button[x]);
            }
            JPanel p2 = new JPanel(new java.awt.GridLayout(1, 3));
            javax.swing.JButton previous = new javax.swing.JButton("<<");
            previous.setFocusPainted(false);
            previous.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent ae) {
                    month--;
                    displayDate();
                }
            });
            p2.add(previous);
            l.setFont(new Font("Segoe UI", Font.BOLD, 14));
            p2.add(l);
            javax.swing.JButton next = new javax.swing.JButton(">>");
            next.setFocusPainted(false);
            next.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent ae) {
                    month++;
                    displayDate();
                }
            });
            p2.add(next);
            d.add(p1, BorderLayout.CENTER);
            d.add(p2, BorderLayout.NORTH);
            d.pack();
            d.setLocationRelativeTo(parent);
            displayDate();
            d.setVisible(true);
        }

        public void displayDate() {
            for (int x = 7; x < button.length; x++) {
                button[x].setText("");
            }
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMMM yyyy");
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(year, month, 1);
            int dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK);
            int daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            for (int x = 6 + dayOfWeek, day = 1; day <= daysInMonth; x++, day++) {
                button[x].setText("" + day);
            }
            l.setText(sdf.format(cal.getTime()));
            d.setTitle("Seleccionar Fecha");
        }

        public String setPickedDate() {
            if (day.equals("")) {
                return day;
            }
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(year, month, Integer.parseInt(day));
            return sdf.format(cal.getTime());
        }
    }
}

