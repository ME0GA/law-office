package law_office;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JPanel> panels = new HashMap<>();
    private final Map<String, JButton> navButtons = new HashMap<>();
    private final String role;
    private final String userName;
    private String current = "";

    private static final String[][] NAV = {
        {"أجندة المحامي", "الكل", "◷"},
        {"المستخدمين والصلاحيات", "محامي صاحب المكتب", "♟"},
        {"الموكلين والتوكيلات", "الكل", "◆"},
        {"الخصوم والشهود", "الكل", "✦"},
        {"القضايا والملفات", "الكل", "▤"},
        {"جدول الجلسات", "الكل", "⚖"},
        {"الأرشيف المستندي", "الكل", "▦"},
        {"الأتعاب والمصروفات", "ماليات", "◉"},
        {"التقارير", "ماليات", "▥"},
        {"الإحصائيات والرسوم", "ماليات", "↗"},
        {"سجل النشاط", "محامي صاحب المكتب", "≡"},
        {"الإعدادات", "جميع", "⚙"},
    };

    public MainFrame(String userName, String role) {
        this.userName = userName;
        this.role = role;
        setTitle(Lang.t("نظام إدارة قضايا ومكاتب المحاماة"));
        setSize(1320, 820);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        content.setBackground(Theme.IVORY);
        add(content, BorderLayout.CENTER);
        add(sidebar(userName), Lang.en ? BorderLayout.WEST : BorderLayout.EAST);
        show("أجندة المحامي");
    }

    public void rebuild(String screen) {
        MainFrame fresh = new MainFrame(userName, role);
        fresh.setVisible(true);
        fresh.show(screen);
        dispose();
    }

    private boolean allowed(String need) {
        if ("جميع".equals(need)) return true;
        if ("محامي صاحب المكتب".equals(role)) return true;
        if ("الكل".equals(need)) return !"محاسب".equals(role);
        if ("ماليات".equals(need))
            return "محاسب".equals(role) || "محامي مشارك".equals(role);
        return need.equals(role);
    }

    private JPanel sidebar(String userName) {
        Theme.GradientPanel side = new Theme.GradientPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(10, 14, 14, 14));
        side.setPreferredSize(new Dimension(272, 0));

        JLabel logo = new JLabel("⚖", SwingConstants.CENTER);
        logo.setFont(new Font("Serif", Font.PLAIN, 58));
        logo.setForeground(Theme.GOLD2);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        JLabel office = new JLabel(Lang.t("مكتب المحاماة"), SwingConstants.CENTER);
        office.setFont(Theme.HEAD);
        office.setForeground(Color.WHITE);
        office.setAlignmentX(CENTER_ALIGNMENT);
        JLabel who = new JLabel(Lang.t(userName), SwingConstants.CENTER);
        who.setFont(Theme.LABEL);
        who.setForeground(Theme.GOLD2);
        who.setAlignmentX(CENTER_ALIGNMENT);
        JLabel roleL = new JLabel(Lang.t(role), SwingConstants.CENTER);
        roleL.setFont(Theme.FIELD);
        roleL.setForeground(new Color(200, 212, 228));
        roleL.setAlignmentX(CENTER_ALIGNMENT);
        JLabel rule = new JLabel("━━━━━━ ◆ ━━━━━━", SwingConstants.CENTER);
        rule.setForeground(Theme.GOLD);
        rule.setAlignmentX(CENTER_ALIGNMENT);

        side.add(logo);
        side.add(office);
        side.add(who);
        side.add(roleL);
        side.add(Box.createVerticalStrut(8));
        side.add(rule);
        side.add(Box.createVerticalStrut(16));

        for (String[] item : NAV) {
            if (!allowed(item[1])) continue;
            JButton b = navButton(item[0]);
            navButtons.put(item[0], b);
            b.addActionListener(e -> show(item[0]));
            side.add(b);
            side.add(Box.createVerticalStrut(3));
        }

        side.add(Box.createVerticalGlue());
        return side;
    }

    public void changePassword() {
        if (DBConnection.currentUser.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    Lang.t("تغيير كلمة المرور غير متاح في الوضع التجريبي"));
            return;
        }
        JDialog dlg = new JDialog(this, Lang.t("تغيير كلمة المرور"), true);
        dlg.setSize(440, 470);
        dlg.setLocationRelativeTo(this);
        Theme.GradientPanel bg = new Theme.GradientPanel();
        bg.setLayout(new java.awt.GridBagLayout());
        dlg.setContentPane(bg);
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new javax.swing.border.EmptyBorder(26, 36, 26, 36));
        card.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        card.setPreferredSize(new Dimension(370, 410));
        JLabel title = new JLabel(Lang.t("تغيير كلمة المرور"), SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JPasswordField currentField = new JPasswordField();
        JPasswordField newField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();
        for (JPasswordField pf : new JPasswordField[]{currentField, newField, confirmField}) {
            pf.setFont(Theme.FIELD);
            pf.setBackground(Theme.FIELD_BG);
            pf.setForeground(Theme.INK);
            pf.setCaretColor(Theme.GOLD2);
            pf.setBorder(new javax.swing.border.CompoundBorder(
                    new javax.swing.border.LineBorder(Theme.LINE),
                    new javax.swing.border.EmptyBorder(9, 14, 9, 14)));
        }
        JButton save = Theme.button(Lang.t("حفظ كلمة المرور"), true);
        save.setAlignmentX(CENTER_ALIGNMENT);
        save.setMaximumSize(new Dimension(300, 50));
        save.addActionListener(e -> {
            String current = new String(currentField.getPassword());
            String next = new String(newField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (current.isEmpty() || next.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, Lang.t("املأ كل الحقول"));
                return;
            }
            if (!next.equals(confirm)) {
                JOptionPane.showMessageDialog(dlg, Lang.t("كلمة المرور الجديدة والتأكيد مش متطابقين"));
                return;
            }
            try (java.sql.Connection con = DBConnection.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(
                         "UPDATE users SET password = ? WHERE username = ? AND password = ?")) {
                ps.setString(1, next);
                ps.setString(2, DBConnection.currentUser);
                ps.setString(3, current);
                if (ps.executeUpdate() == 0) {
                    JOptionPane.showMessageDialog(dlg, Lang.t("كلمة المرور الحالية غير صحيحة"));
                    return;
                }
                DBConnection.logActivity(Lang.t("تغيير كلمة المرور"), DBConnection.currentUser);
                JOptionPane.showMessageDialog(dlg, Lang.t("تم تغيير كلمة المرور بنجاح"));
                dlg.dispose();
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(dlg, Lang.t("خطأ: ") + ex.getMessage());
            }
        });
        card.add(title);
        card.add(Box.createVerticalStrut(18));
        card.add(Theme.label(Lang.t("كلمة المرور الحالية:")));
        card.add(currentField);
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.label(Lang.t("كلمة المرور الجديدة:")));
        card.add(newField);
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.label(Lang.t("تأكيد كلمة المرور الجديدة:")));
        card.add(confirmField);
        card.add(Box.createVerticalStrut(22));
        card.add(save);
        bg.add(card);
        dlg.setVisible(true);
    }

    private JButton navButton(String key) {
        JButton b = new JButton(Lang.t(key)) {
            private boolean hover;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = key.equals(current);
                if (selected || hover) {
                    g2.setColor(selected ? new Color(201, 162, 39, 55) : new Color(255, 255, 255, 28));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                }
                if (selected) {
                    g2.setColor(Theme.GOLD);
                    g2.fill(new RoundRectangle2D.Float(getWidth() - 5, 8, 4, getHeight() - 16, 4, 4));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.BTN);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setHorizontalAlignment(Lang.en ? SwingConstants.LEFT : SwingConstants.RIGHT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(248, 42));
        b.setAlignmentX(CENTER_ALIGNMENT);
        return b;
    }

    private void show(String name) {
        current = name;
        navButtons.values().forEach(JButton::repaint);
        JPanel p = panels.get(name);
        if (p == null) {
            switch (name) {
                case "أجندة المحامي":          p = new DashboardPanel(); break;
                case "المستخدمين والصلاحيات":  p = new UsersPanel(); break;
                case "الموكلين والتوكيلات":    p = new ClientsPanel(); break;
                case "الخصوم والشهود":         p = new OpponentsPanel(); break;
                case "القضايا والملفات":       p = new CasesPanel(); break;
                case "جدول الجلسات":           p = new SessionsPanel(); break;
                case "الأرشيف المستندي":       p = new DocumentsPanel(); break;
                case "الأتعاب والمصروفات":     p = new FeesPanel(); break;
                case "الإحصائيات والرسوم":     p = new StatsPanel(); break;
                case "سجل النشاط":             p = new ActivityPanel(); break;
                case "الإعدادات":              p = new SettingsPanel(this); break;
                default:                       p = new ReportsPanel();
            }
            panels.put(name, p);
            content.add(p, name);
        } else if (p instanceof CrudPanel) {
            ((CrudPanel) p).loadData();
        } else if (p instanceof DashboardPanel) {
            ((DashboardPanel) p).load();
        }
        cards.show(content, name);
    }
}
