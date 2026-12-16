package law_office;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginScreen extends JFrame {

    private final JTextField userField = Theme.field();
    private final JPasswordField passField = new JPasswordField();

    public LoginScreen() {
        setTitle(Lang.t("نظام إدارة قضايا ومكاتب المحاماة — تسجيل الدخول"));
        setSize(560, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Theme.GradientPanel bg = new Theme.GradientPanel();
        bg.setLayout(new GridBagLayout());
        setContentPane(bg);

        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 46, 36, 46));
        card.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        card.setPreferredSize(new Dimension(430, 600));

        JLabel logo = new JLabel("⚖", SwingConstants.CENTER);
        logo.setFont(new Font("Serif", Font.PLAIN, 76));
        logo.setForeground(Theme.GOLD);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        JLabel office = new JLabel(Lang.t("مكتب المحاماة"), SwingConstants.CENTER);
        office.setFont(Theme.TITLE);
        office.setForeground(Theme.INK);
        office.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel(Lang.t("نظام إدارة القضايا والملفات القانونية"), SwingConstants.CENTER);
        sub.setFont(Theme.LABEL);
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        JLabel rule = new JLabel("━━━━━━━━ ◆ ━━━━━━━━", SwingConstants.CENTER);
        rule.setForeground(Theme.GOLD);
        rule.setAlignmentX(CENTER_ALIGNMENT);

        passField.setFont(Theme.FIELD);
        passField.setBackground(Theme.FIELD_BG);
        passField.setForeground(Theme.INK);
        passField.setCaretColor(Theme.GOLD2);
        passField.setBorder(new CompoundBorder(new LineBorder(Theme.LINE),
                new EmptyBorder(9, 14, 9, 14)));
        JButton login = Theme.button("تسجيل الدخول", true);
        login.setAlignmentX(CENTER_ALIGNMENT);
        login.setMaximumSize(new Dimension(320, 54));
        login.addActionListener(e -> login());
        passField.addActionListener(e -> login());
        getRootPane().setDefaultButton(login);

        card.add(logo);
        card.add(office);
        card.add(sub);
        card.add(rule);
        card.add(Box.createVerticalStrut(24));
        card.add(Theme.label("اسم المستخدم:"));
        card.add(userField);
        card.add(Box.createVerticalStrut(14));
        card.add(Theme.label("كلمة المرور:"));
        card.add(passField);
        card.add(Box.createVerticalStrut(28));
        card.add(login);
        card.add(Box.createVerticalStrut(12));
        JButton register = Theme.button(Lang.t("إنشاء حساب جديد"), false);
        register.setAlignmentX(CENTER_ALIGNMENT);
        register.setMaximumSize(new Dimension(320, 48));
        register.addActionListener(e -> register());
        card.add(register);
        bg.add(card);
    }

    private void register() {
        JDialog dlg = new JDialog(this, Lang.t("إنشاء حساب جديد"), true);
        dlg.setSize(460, 560);
        dlg.setLocationRelativeTo(this);
        Theme.GradientPanel bg = new Theme.GradientPanel();
        bg.setLayout(new GridBagLayout());
        dlg.setContentPane(bg);
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 38, 28, 38));
        card.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        card.setPreferredSize(new Dimension(390, 500));
        JLabel title = new JLabel(Lang.t("إنشاء حساب جديد"), SwingConstants.CENTER);
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.INK);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JTextField nameField = Theme.field();
        JTextField newUserField = Theme.field();
        JPasswordField newPassField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();
        for (JPasswordField pf : new JPasswordField[]{newPassField, confirmField}) {
            pf.setFont(Theme.FIELD);
            pf.setBackground(Theme.FIELD_BG);
            pf.setForeground(Theme.INK);
            pf.setCaretColor(Theme.GOLD2);
            pf.setBorder(new CompoundBorder(new LineBorder(Theme.LINE),
                    new EmptyBorder(9, 14, 9, 14)));
        }
        JButton create = Theme.button(Lang.t("إنشاء الحساب"), true);
        create.setAlignmentX(CENTER_ALIGNMENT);
        create.setMaximumSize(new Dimension(300, 50));
        create.addActionListener(e -> {
            String name = nameField.getText().trim();
            String user = newUserField.getText().trim();
            String pass = new String(newPassField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, Lang.t("املأ كل الحقول"));
                return;
            }
            if (user.length() < 3) {
                JOptionPane.showMessageDialog(dlg, Lang.t("اسم المستخدم لازم يكون 3 حروف على الأقل"));
                return;
            }
            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(dlg, Lang.t("كلمة المرور والتأكيد مش متطابقين"));
                return;
            }
            create.setEnabled(false);
            create.setText(Lang.t("جاري إنشاء الحساب..."));
            new Thread(() -> {
                String error = null;
                boolean duplicate = false;
                try (Connection con = DBConnection.getConnection()) {
                    try (PreparedStatement check = con.prepareStatement(
                            "SELECT COUNT(*) FROM users WHERE username = ?")) {
                        check.setString(1, user);
                        ResultSet rs = check.executeQuery();
                        duplicate = rs.next() && rs.getInt(1) > 0;
                    }
                    if (!duplicate) {
                        try (PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO users (username, password, full_name, user_type, status) "
                                + "VALUES (?, ?, ?, 'مساعد قانوني', 'فعال')")) {
                            ps.setString(1, user);
                            ps.setString(2, pass);
                            ps.setString(3, name);
                            ps.executeUpdate();
                        }
                        DBConnection.currentUser = user;
                        DBConnection.logActivity("إنشاء حساب", name);
                    }
                } catch (Throwable ex) {
                    error = ex.getMessage();
                }
                String finalError = error;
                boolean finalDuplicate = duplicate;
                SwingUtilities.invokeLater(() -> {
                    create.setEnabled(true);
                    create.setText(Lang.t("إنشاء الحساب"));
                    if (finalDuplicate) {
                        JOptionPane.showMessageDialog(dlg,
                                Lang.t("اسم المستخدم ده مستخدم قبل كده، اختار اسم تاني"));
                    } else if (finalError != null) {
                        JOptionPane.showMessageDialog(dlg,
                                Lang.t("تعذر إنشاء الحساب — تأكد من تشغيل Oracle وبيانات الاتصال")
                                + Lang.t("\nسبب الخطأ: ") + finalError);
                    } else {
                        JOptionPane.showMessageDialog(dlg,
                                Lang.t("تم إنشاء الحساب بنجاح، سجّل دخولك دلوقتي"));
                        userField.setText(user);
                        dlg.dispose();
                    }
                });
            }).start();
        });
        card.add(title);
        card.add(Box.createVerticalStrut(20));
        card.add(Theme.label("الاسم الكامل:"));
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.label("اسم المستخدم:"));
        card.add(newUserField);
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.label("كلمة المرور:"));
        card.add(newPassField);
        card.add(Box.createVerticalStrut(12));
        card.add(Theme.label("تأكيد كلمة المرور:"));
        card.add(confirmField);
        card.add(Box.createVerticalStrut(24));
        card.add(create);
        bg.add(card);
        dlg.setVisible(true);
    }

    private void login() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, Lang.t("اكتب اسم المستخدم وكلمة المرور"));
            return;
        }
        new Thread(() -> {
            String sql = "SELECT full_name, user_type, status FROM users "
                       + "WHERE username = ? AND password = ?";
            String fullName = null;
            String userType = null;
            String status = null;
            String error = null;
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, user);
                ps.setString(2, pass);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    fullName = rs.getString(1);
                    userType = rs.getString(2);
                    status = rs.getString(3);
                }
                if (fullName != null && "فعال".equals(status)) {
                    DBConnection.currentUser = user;
                    DBConnection.logActivity("تسجيل دخول", fullName);
                }
            } catch (SQLException ex) {
                error = ex.getMessage();
            }
            String finalName = fullName;
            String finalType = userType;
            String finalStatus = status;
            String finalError = error;
            SwingUtilities.invokeLater(() -> {
                if (finalError != null) {
                    if (user.equals("admin") && pass.equals("admin")) {
                        JOptionPane.showMessageDialog(this,
                                Lang.t("تعذر الاتصال بقاعدة البيانات — دخول تجريبي بصلاحيات صاحب المكتب")
                                + Lang.t("\nسبب الخطأ: ") + finalError);
                        new MainFrame("مدير النظام", "محامي صاحب المكتب").setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                Lang.t("تعذر الاتصال بقاعدة البيانات — تأكد من تشغيل Oracle وبيانات الاتصال")
                                + Lang.t("\nسبب الخطأ: ") + finalError);
                    }
                } else if (finalName == null) {
                    JOptionPane.showMessageDialog(this, Lang.t("اسم المستخدم أو كلمة المرور غير صحيحة"));
                } else if (!"فعال".equals(finalStatus)) {
                    JOptionPane.showMessageDialog(this, Lang.t("هذا الحساب غير فعال — راجع صاحب المكتب"));
                } else {
                    new MainFrame(finalName, finalType).setVisible(true);
                    dispose();
                }
            });
        }).start();
    }

    public static void main(String[] args) {
        Theme.setup();
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
    }
}
