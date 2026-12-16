package law_office;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class DashboardPanel extends JPanel {

    private final DefaultTableModel sessionsModel = new DefaultTableModel(
            new String[]{Lang.t("التاريخ"),Lang.t("الوقت"),Lang.t("رقم القضية"),Lang.t("الموكل"),Lang.t("المحكمة"),Lang.t("المحامي المكلف"),Lang.t("الحالة")}, 0);
    private final DefaultTableModel alertsModel = new DefaultTableModel(
            new String[]{Lang.t("التنبيه"),Lang.t("رقم القضية"),Lang.t("الموكل"),Lang.t("التاريخ / الحالة")}, 0);
    private final DefaultTableModel searchModel = new DefaultTableModel(
            new String[]{Lang.t("النوع"),Lang.t("الكود"),Lang.t("الاسم / الرقم"),Lang.t("تفاصيل")}, 0);
    private final JTextField searchField = Theme.field();
    private final JLabel status = new JLabel(" ");
    private final JLabel[] statNums = new JLabel[4];

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(Theme.IVORY);
        head.add(Theme.titleBar("المتابعة اليومية — أجندة المحامي"), BorderLayout.NORTH);
        add(head, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setBackground(Theme.IVORY);
        stats.setBorder(new javax.swing.border.EmptyBorder(10, 12, 0, 12));
        stats.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        String[] statNames = {"قضايا متداولة", "جلسات اليوم", "إجمالي الموكلين", "المتبقي على الموكلين"};
        String[] statIcons = {"▤", "⚖", "◆", "◉"};
        for (int i = 0; i < 4; i++) {
            Theme.GradientPanel card = new Theme.GradientPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new javax.swing.border.EmptyBorder(14, 16, 14, 16));
            JLabel ic = new JLabel(statIcons[i] + "  " + Lang.t(statNames[i]));
            ic.setFont(Theme.LABEL);
            ic.setForeground(Theme.GOLD2);
            ic.setAlignmentX(CENTER_ALIGNMENT);
            statNums[i] = new JLabel("—", SwingConstants.CENTER);
            statNums[i].setFont(new Font("Segoe UI", Font.BOLD, 36));
            statNums[i].setForeground(Color.WHITE);
            statNums[i].setAlignmentX(CENTER_ALIGNMENT);
            card.add(ic);
            card.add(statNums[i]);
            stats.add(card);
        }
        head.add(stats, BorderLayout.SOUTH);
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 8));
        center.setBackground(Theme.IVORY);
        center.setBorder(new EmptyBorder(8, 12, 0, 12));
        center.add(section("رول جلسات اليوم وغداً", sessionsModel));
        center.add(section("تنبيهات المهل القانونية والجلسات القريبة", alertsModel));
        add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setBackground(Theme.IVORY);
        south.setBorder(new EmptyBorder(0, 12, 10, 12));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        bar.setBackground(Theme.IVORY);
        bar.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        searchField.setPreferredSize(new Dimension(320, 38));
        JButton go = Theme.button("بحث شامل", true);
        go.addActionListener(e -> search());
        JButton refresh = Theme.button("تحديث الأجندة", false);
        refresh.addActionListener(e -> load());
        bar.add(Theme.label("ابحث برقم القضية أو اسم الموكل أو الخصم أو رقم التوكيل:"));
        bar.add(searchField); bar.add(go); bar.add(refresh);
        south.add(bar, BorderLayout.NORTH);
        JTable t = new JTable(searchModel);
        Theme.styleTable(t);
        t.setPreferredScrollableViewportSize(new Dimension(0, 120));
        south.add(scrollOf(t), BorderLayout.CENTER);
        status.setFont(Theme.FIELD);
        south.add(status, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        load();
    }

    private JPanel section(String title, DefaultTableModel m) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Theme.IVORY);
        JLabel l = Theme.label(title);
        l.setFont(Theme.HEAD);
        p.add(l, BorderLayout.NORTH);
        JTable t = new JTable(m);
        Theme.styleTable(t);
        p.add(scrollOf(t), BorderLayout.CENTER);
        return p;
    }

    private void fill(DefaultTableModel m, String sql, String param) {
        m.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            int n = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[n];
                for (int i = 0; i < n; i++) {
                    Object o = rs.getObject(i + 1);
                    String s = o == null ? "" : o.toString();
                    row[i] = s.length() > 10 && s.charAt(4) == '-' ? s.substring(0, 10) : s;
                }
                m.addRow(row);
            }
        } catch (SQLException ex) {
            status.setText(Lang.t("تعذر الاتصال بقاعدة البيانات — تأكد من تشغيل Oracle وبيانات الاتصال"));
        }
    }

    private JScrollPane scrollOf(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBorder(new javax.swing.border.LineBorder(Theme.LINE));
        return sp;
    }

    public void load() {
        String[] statSql = {
            "SELECT COUNT(*) FROM cases WHERE case_status = 'متداولة'",
            "SELECT COUNT(*) FROM sessions WHERE session_date = TRUNC(SYSDATE)",
            "SELECT COUNT(*) FROM clients",
            "SELECT NVL(SUM(remaining_amount),0) FROM fees_expenses WHERE remaining_amount > 0"};
        try (Connection con = DBConnection.getConnection()) {
            for (int i = 0; i < 4; i++) {
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery(statSql[i])) {
                    if (rs.next()) {
                        double v = rs.getDouble(1);
                        statNums[i].setText(i == 3 ? String.format("%,.0f", v)
                                                   : String.valueOf((long) v));
                    }
                }
            }
        } catch (SQLException ex) {
        }
        fill(sessionsModel,
            "SELECT s.session_date, s.session_time, c.court_case_number, cl.client_name, "
            + "c.court_name, s.assigned_lawyer, s.session_status "
            + "FROM sessions s JOIN cases c ON s.case_code = c.case_code "
            + "JOIN clients cl ON c.client_code = cl.client_code "
            + "WHERE s.session_date BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 1 "
            + "ORDER BY s.session_date, s.assigned_lawyer", null);
        fill(alertsModel,
            "SELECT 'جلسة قريبة', c.court_case_number, cl.client_name, TO_CHAR(s.session_date,'YYYY-MM-DD') "
            + "FROM sessions s JOIN cases c ON s.case_code = c.case_code "
            + "JOIN clients cl ON c.client_code = cl.client_code "
            + "WHERE s.session_date BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 "
            + "AND s.session_status = 'قادمة' "
            + "UNION ALL "
            + "SELECT 'قضية محجوزة للحكم', c.court_case_number, cl.client_name, c.case_status "
            + "FROM cases c JOIN clients cl ON c.client_code = cl.client_code "
            + "WHERE c.case_status = 'محجوزة للحكم'", null);
    }

    private void search() {
        String q = "%" + searchField.getText().trim() + "%";
        searchModel.setRowCount(0);
        String[][] queries = {
            {"قضية", "SELECT 'قضية', TO_CHAR(case_code), court_case_number, court_name || ' - ' || case_status "
                    + "FROM cases WHERE court_case_number LIKE ? OR TO_CHAR(case_code) LIKE ?"},
            {"موكل", "SELECT 'موكل', TO_CHAR(client_code), client_name, 'توكيل: ' || NVL(poa_number,'-') "
                    + "FROM clients WHERE client_name LIKE ? OR poa_number LIKE ?"},
            {"خصم", "SELECT 'خصم', TO_CHAR(opponent_code), opponent_name, NVL(opponent_role,'-') "
                    + "FROM opponents WHERE opponent_name LIKE ? OR lawyer_name LIKE ?"},
        };
        try (Connection con = DBConnection.getConnection()) {
            for (String[] qq : queries) {
                try (PreparedStatement ps = con.prepareStatement(qq[1])) {
                    ps.setString(1, q); ps.setString(2, q);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        String detail = rs.getString(4);
                        if (detail != null && detail.startsWith("توكيل: "))
                            detail = Lang.t("رقم التوكيل") + ": " + detail.substring(7);
                        searchModel.addRow(new Object[]{rs.getString(1), rs.getString(2),
                                rs.getString(3), detail});
                    }
                }
            }
            status.setText(Lang.t("نتائج البحث: ") + searchModel.getRowCount());
        } catch (SQLException ex) {
            status.setText(Lang.t("تعذر الاتصال بقاعدة البيانات — تأكد من تشغيل Oracle وبيانات الاتصال"));
        }
    }
}
