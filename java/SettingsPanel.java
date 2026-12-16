package law_office;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class SettingsPanel extends JPanel {

    public SettingsPanel(MainFrame frame) {
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        setComponentOrientation(Lang.en
                ? ComponentOrientation.LEFT_TO_RIGHT
                : ComponentOrientation.RIGHT_TO_LEFT);
        add(Theme.titleBar("الإعدادات"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(18, 60, 18, 60));
        body.setComponentOrientation(getComponentOrientation());

        body.add(section(Lang.t("اللغة")));
        JPanel langRow = row();
        JButton arabic = Theme.button("العربية", !Lang.en);
        JButton english = Theme.button("English", Lang.en);
        arabic.addActionListener(e -> {
            if (Lang.en) {
                Lang.setEn(false);
                frame.rebuild("الإعدادات");
            }
        });
        english.addActionListener(e -> {
            if (!Lang.en) {
                Lang.setEn(true);
                frame.rebuild("الإعدادات");
            }
        });
        langRow.add(arabic);
        langRow.add(english);
        body.add(langRow);
        body.add(Box.createVerticalStrut(26));

        body.add(section(Lang.t("المظهر")));
        JPanel themeRow = row();
        JButton dark = Theme.button(Lang.t("الوضع الغامق"), Theme.dark);
        JButton light = Theme.button(Lang.t("الوضع الفاتح"), !Theme.dark);
        dark.addActionListener(e -> {
            if (!Theme.dark) {
                Theme.setDark(true);
                frame.rebuild("الإعدادات");
            }
        });
        light.addActionListener(e -> {
            if (Theme.dark) {
                Theme.setDark(false);
                frame.rebuild("الإعدادات");
            }
        });
        themeRow.add(dark);
        themeRow.add(light);
        body.add(themeRow);
        body.add(Box.createVerticalStrut(26));

        body.add(section(Lang.t("تغيير كلمة المرور")));
        JPanel passRow = row();
        JButton change = Theme.button(Lang.t("تغيير كلمة المرور"), false);
        change.addActionListener(e -> frame.changePassword());
        passRow.add(change);
        body.add(passRow);
        body.add(Box.createVerticalStrut(26));

        body.add(section(Lang.t("تسجيل الخروج")));
        JPanel outRow = row();
        JButton out = Theme.button(Lang.t("تسجيل الخروج"), true);
        out.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            frame.dispose();
        });
        outRow.add(out);
        body.add(outRow);
        body.add(Box.createVerticalGlue());

        add(body, BorderLayout.CENTER);
    }

    private JLabel section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.HEAD);
        l.setForeground(Theme.GOLD2);
        l.setAlignmentX(Lang.en ? LEFT_ALIGNMENT : RIGHT_ALIGNMENT);
        return l;
    }

    private JPanel row() {
        JPanel p = new JPanel(new FlowLayout(
                Lang.en ? FlowLayout.LEFT : FlowLayout.RIGHT, 12, 8));
        p.setOpaque(false);
        p.setAlignmentX(Lang.en ? LEFT_ALIGNMENT : RIGHT_ALIGNMENT);
        p.setComponentOrientation(getComponentOrientation());
        return p;
    }
}
