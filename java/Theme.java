package law_office;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class Theme {

    public static final Color NAVY  = new Color(10, 24, 40);
    public static final Color NAVY2 = new Color(17, 40, 64);
    public static final Color NAVY3 = new Color(24, 54, 86);
    public static final Color GOLD  = new Color(201, 162, 39);
    public static final Color GOLD2 = new Color(232, 197, 92);
    public static Color IVORY = new Color(12, 20, 32);
    public static Color CARD  = new Color(19, 31, 46);
    public static Color INK   = new Color(235, 238, 245);
    public static Color ROW2  = new Color(25, 39, 57);
    public static Color LINE  = new Color(43, 61, 83);
    public static Color MUTED = new Color(170, 182, 202);
    public static Color FIELD_BG = new Color(15, 25, 39);
    public static Color HOVER = new Color(31, 48, 69);
    public static Color LABEL_FG = new Color(222, 228, 240);
    public static boolean dark = true;

    public static void setDark(boolean d) {
        dark = d;
        if (d) {
            IVORY = new Color(12, 20, 32);
            CARD = new Color(19, 31, 46);
            INK = new Color(235, 238, 245);
            ROW2 = new Color(25, 39, 57);
            LINE = new Color(43, 61, 83);
            MUTED = new Color(170, 182, 202);
            FIELD_BG = new Color(15, 25, 39);
            HOVER = new Color(31, 48, 69);
            LABEL_FG = new Color(222, 228, 240);
        } else {
            IVORY = new Color(246, 242, 233);
            CARD = Color.WHITE;
            INK = new Color(26, 38, 54);
            ROW2 = new Color(240, 234, 220);
            LINE = new Color(214, 203, 178);
            MUTED = new Color(100, 112, 130);
            FIELD_BG = Color.WHITE;
            HOVER = new Color(238, 230, 210);
            LABEL_FG = NAVY;
        }
        java.util.prefs.Preferences.userNodeForPackage(Theme.class)
                .putBoolean("dark", d);
        lafDone = false;
        setup();
    }

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 34);
    public static final Font HEAD  = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font LABEL = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FIELD = new Font("Segoe UI", Font.PLAIN, 17);
    public static final Font BTN   = new Font("Segoe UI", Font.BOLD, 17);


    public static class ScalesLogo extends JComponent {
        public ScalesLogo(int w, int h) {
            setPreferredSize(new Dimension(w, h));
            setMaximumSize(new Dimension(w, h));
            setAlignmentX(CENTER_ALIGNMENT);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int top = (int) (h * 0.10);
            int beamY = (int) (h * 0.24);
            int panY = (int) (h * 0.66);
            int baseY = (int) (h * 0.90);
            int arm = (int) (w * 0.36);
            int panW = (int) (w * 0.20);
            g2.setColor(GOLD2);
            g2.setStroke(new BasicStroke(Math.max(2f, h / 26f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(cx - h / 22, top - h / 22, h / 11, h / 11);
            g2.drawLine(cx, top + h / 22, cx, baseY);
            g2.drawLine(cx - arm, beamY, cx + arm, beamY);
            g2.drawLine(cx - arm, beamY, cx - arm - panW / 2, panY);
            g2.drawLine(cx - arm, beamY, cx - arm + panW / 2, panY);
            g2.drawLine(cx + arm, beamY, cx + arm - panW / 2, panY);
            g2.drawLine(cx + arm, beamY, cx + arm + panW / 2, panY);
            g2.drawArc(cx - arm - panW / 2, panY - panW / 4, panW, panW / 2, 180, 180);
            g2.drawArc(cx + arm - panW / 2, panY - panW / 4, panW, panW / 2, 180, 180);
            g2.drawLine(cx - panW / 2, baseY, cx + panW / 2, baseY);
            g2.dispose();
        }
    }

    public static class GradientPanel extends JPanel {
        public GradientPanel() { setOpaque(true); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, NAVY3, 0, getHeight(), NAVY));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setPaint(new GradientPaint(0, 0, new Color(201, 162, 39, 60),
                    getWidth(), 0, new Color(201, 162, 39, 0)));
            g2.fillRect(0, 0, getWidth(), 3);
            g2.dispose();
        }
    }

    public static class CardPanel extends JPanel {
        public CardPanel() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(13, 34, 56, 45));
            g2.fill(new RoundRectangle2D.Float(3, 5, getWidth() - 6, getHeight() - 6, 22, 22));
            g2.setColor(CARD);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 6, getHeight() - 6, 22, 22));
            g2.setColor(LINE);
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 7, getHeight() - 7, 22, 22));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundButton extends JButton {
        private final boolean primary;
        private boolean hover;
        RoundButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(BTN);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(11, 26, 11, 26));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(GOLD2);
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);
            if (primary) {
                g2.setPaint(new GradientPaint(0, 0, hover ? NAVY3 : NAVY2, 0, getHeight(), NAVY));
                g2.fill(r);
                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(r);
            } else {
                g2.setColor(hover ? HOVER : CARD);
                g2.fill(r);
                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(r);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class RoundField extends JTextField {
        RoundField() {
            setFont(FIELD);
            setForeground(INK);
            setCaretColor(GOLD2);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { repaint(); }
                public void focusLost(FocusEvent e) { repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D r = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
            g2.setColor(isEnabled() ? FIELD_BG : ROW2);
            g2.fill(r);
            g2.setColor(hasFocus() ? GOLD : LINE);
            g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1.1f));
            g2.draw(r);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static boolean lafDone;
    public static void setup() {
        if (lafDone) return;
        lafDone = true;
        dark = java.util.prefs.Preferences.userNodeForPackage(Theme.class)
                .getBoolean("dark", true);
        if (!dark) {
            IVORY = new Color(246, 242, 233);
            CARD = Color.WHITE;
            INK = new Color(26, 38, 54);
            ROW2 = new Color(240, 234, 220);
            LINE = new Color(214, 203, 178);
            MUTED = new Color(100, 112, 130);
            FIELD_BG = Color.WHITE;
            HOVER = new Color(238, 230, 210);
            LABEL_FG = NAVY;
        }
        try {
            Class<?> laf = Class.forName(dark
                    ? "com.formdev.flatlaf.FlatDarkLaf"
                    : "com.formdev.flatlaf.FlatLightLaf");
            laf.getMethod("setup").invoke(null);
            UIManager.put("Component.arc", 16);
            UIManager.put("Button.arc", 16);
            UIManager.put("TextComponent.arc", 14);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Component.accentColor", GOLD);
            UIManager.put("Component.focusColor", GOLD);
            UIManager.put("TableHeader.background", NAVY);
            UIManager.put("TableHeader.foreground", GOLD2);
            UIManager.put("TableHeader.separatorColor", GOLD);
            UIManager.put("Table.rowHeight", 34);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.trackArc", 999);
            UIManager.put("TitlePane.background", NAVY);
            UIManager.put("TitlePane.foreground", Color.WHITE);
        } catch (Throwable ignored) {
        }
    }


    public static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;
        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 3, h - 3, radius, radius));
            g2.dispose();
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 6, 6, 6);
        }
    }

    public static javax.swing.border.Border screenFrame() {
        return new CompoundBorder(new EmptyBorder(14, 16, 14, 16),
                new RoundedBorder(new Color(201, 162, 39, 140), 22));
    }

    public static JPanel titleBar(String text) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(4, 6, 8, 6));
        GradientPanel p = new GradientPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY3, 0, getHeight(), NAVY2));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
                g2.setColor(new Color(201, 162, 39, 160));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 18, 18));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setLayout(new BorderLayout());
        JLabel l = new JLabel(Lang.t(text), SwingConstants.CENTER);
        l.setFont(HEAD);
        l.setForeground(GOLD2);
        l.setBorder(new EmptyBorder(12, 10, 12, 10));
        p.add(l, BorderLayout.CENTER);
        wrap.add(p, BorderLayout.CENTER);
        return wrap;
    }

    public static JButton button(String text, boolean primary) {
        return new RoundButton(Lang.t(text), primary);
    }

    public static JTextField field() { return new RoundField(); }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FIELD);
        c.setBackground(CARD);
        c.setForeground(INK);
        c.setBorder(new LineBorder(LINE));
        c.setComponentOrientation(Lang.en
                ? ComponentOrientation.LEFT_TO_RIGHT
                : ComponentOrientation.RIGHT_TO_LEFT);
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                Object shown = value == null ? null : Lang.t(value.toString());
                return super.getListCellRendererComponent(list, shown, index,
                        isSelected, cellHasFocus);
            }
        });
        return c;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(Lang.t(text));
        l.setFont(LABEL);
        l.setForeground(LABEL_FG);
        return l;
    }

    public static void styleTable(JTable t) {
        t.setFont(FIELD);
        t.setRowHeight(34);
        t.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(NAVY2);
        t.setSelectionForeground(Color.WHITE);
        JTableHeader h = t.getTableHeader();
        h.setFont(LABEL);
        h.setPreferredSize(new Dimension(0, 42));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, v, sel, foc, row, col);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBackground(NAVY);
                l.setForeground(GOLD2);
                l.setFont(LABEL);
                l.setBorder(new MatteBorder(0, 0, 2, 0, GOLD));
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, v, sel, foc, row, col);
                if (v != null) setText(Lang.t(v.toString()));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(4, 8, 4, 8));
                if (!sel) { c.setBackground(row % 2 == 0 ? CARD : ROW2); c.setForeground(INK); }
                return c;
            }
        });
    }
}
