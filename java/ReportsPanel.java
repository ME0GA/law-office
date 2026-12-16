package law_office;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ReportsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel();
    private final JTextField caseField = Theme.field();
    private final JLabel status = new JLabel(Lang.t("اختار تقرير من الأزرار اللي فوق"));

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        add(Theme.titleBar("صفحة التقارير"), BorderLayout.NORTH);

        JPanel bar = new JPanel(new GridLayout(2, 3, 10, 10));
        bar.setBackground(Theme.IVORY);
        bar.setBorder(new EmptyBorder(10, 12, 0, 12));
        bar.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        String[] names = {
            "رول الجلسات اليومي والأسبوعي",
            "القضايا المتداولة",
            "الأحكام والقضايا المنتهية",
            "كشف حساب قضية معينة",
            "الأتعاب المتأخرة والمتبقي",
            "المواعيد والمهل القادمة"};
        for (int i = 0; i < names.length; i++) {
            JButton b = Theme.button(names[i], i == 0);
            final int idx = i;
            b.addActionListener(e -> run(idx));
            bar.add(b);
        }

        JPanel mid = new JPanel(new FlowLayout(Lang.en ? FlowLayout.LEFT : FlowLayout.RIGHT, 10, 2));
        mid.setBackground(Theme.IVORY);
        mid.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        caseField.setPreferredSize(new Dimension(140, 36));
        mid.add(Theme.label("كود القضية (لتقرير كشف الحساب):"));
        mid.add(caseField);

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setBackground(Theme.IVORY);
        top.add(bar, BorderLayout.CENTER);
        top.add(mid, BorderLayout.SOUTH);
        add(top, BorderLayout.CENTER);

        JTable t = new JTable(model);
        Theme.styleTable(t);
        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setBackground(Theme.IVORY);
        bottom.setBorder(new EmptyBorder(0, 12, 10, 12));
        t.setPreferredScrollableViewportSize(new Dimension(0, 300));
        bottom.add(scrollOf(t), BorderLayout.CENTER);
        status.setFont(Theme.FIELD);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private void run(int idx) {
        String sql;
        String param = null;
        switch (idx) {
            case 0:
                sql = "SELECT s.session_date AS \"تاريخ الجلسة\", s.session_time AS \"الوقت\", "
                    + "c.court_case_number AS \"رقم القضية\", cl.client_name AS \"الموكل\", "
                    + "c.court_name AS \"المحكمة\", s.assigned_lawyer AS \"المحامي\", s.session_status AS \"الحالة\" "
                    + "FROM sessions s JOIN cases c ON s.case_code=c.case_code "
                    + "JOIN clients cl ON c.client_code=cl.client_code "
                    + "WHERE s.session_date BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE)+7 "
                    + "ORDER BY s.session_date";
                break;
            case 1:
                sql = "SELECT c.case_code AS \"كود القضية\", c.court_case_number AS \"رقم القضية\", "
                    + "cl.client_name AS \"الموكل\", c.court_name AS \"المحكمة\", c.case_type AS \"النوع\", "
                    + "c.responsible_lawyer AS \"المحامي المسؤول\" "
                    + "FROM cases c JOIN clients cl ON c.client_code=cl.client_code "
                    + "WHERE c.case_status='متداولة' ORDER BY c.court_name, c.case_type";
                break;
            case 2:
                sql = "SELECT c.case_code AS \"كود القضية\", c.court_case_number AS \"رقم القضية\", "
                    + "cl.client_name AS \"الموكل\", c.court_name AS \"المحكمة\", c.case_status AS \"النتيجة\" "
                    + "FROM cases c JOIN clients cl ON c.client_code=cl.client_code "
                    + "WHERE c.case_status IN ('منتهية','كسبت','خسرت') ORDER BY c.case_code";
                break;
            case 3:
                if (caseField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, Lang.t("اكتب كود القضية الأول"));
                    return;
                }
                param = caseField.getText().trim();
                sql = "SELECT f.invoice_code AS \"كود الفاتورة\", cl.client_name AS \"الموكل\", "
                    + "f.total_fees AS \"الأتعاب\", f.actual_expenses AS \"المصروفات\", "
                    + "f.paid_amount AS \"المدفوع\", f.remaining_amount AS \"المتبقي\", "
                    + "f.payment_method AS \"طريقة الدفع\", f.payment_date AS \"التاريخ\" "
                    + "FROM fees_expenses f JOIN clients cl ON f.client_code=cl.client_code "
                    + "WHERE f.case_code = ? ORDER BY f.invoice_code";
                break;
            case 4:
                sql = "SELECT cl.client_name AS \"الموكل\", c.court_case_number AS \"رقم القضية\", "
                    + "f.total_fees AS \"الأتعاب\", f.actual_expenses AS \"المصروفات\", "
                    + "f.paid_amount AS \"المدفوع\", f.remaining_amount AS \"المتبقي على الموكل\" "
                    + "FROM fees_expenses f JOIN clients cl ON f.client_code=cl.client_code "
                    + "JOIN cases c ON f.case_code=c.case_code "
                    + "WHERE f.remaining_amount > 0 ORDER BY f.remaining_amount DESC";
                break;
            default:
                sql = "SELECT s.session_date AS \"الميعاد\", c.court_case_number AS \"رقم القضية\", "
                    + "cl.client_name AS \"الموكل\", s.required_prep AS \"المطلوب إعداده\", "
                    + "s.assigned_lawyer AS \"المحامي\", s.session_status AS \"الحالة\" "
                    + "FROM sessions s JOIN cases c ON s.case_code=c.case_code "
                    + "JOIN clients cl ON c.client_code=cl.client_code "
                    + "WHERE s.session_date BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE)+14 "
                    + "ORDER BY s.session_date";
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, Integer.parseInt(param));
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            String[] cols = new String[n];
            for (int i = 0; i < n; i++) cols[i] = Lang.t(md.getColumnLabel(i + 1));
            model.setColumnIdentifiers(cols);
            model.setRowCount(0);
            while (rs.next()) {
                Object[] row = new Object[n];
                for (int i = 0; i < n; i++) {
                    Object o = rs.getObject(i + 1);
                    String s = o == null ? "" : o.toString();
                    row[i] = s.length() > 10 && s.charAt(4) == '-' ? s.substring(0, 10) : s;
                }
                model.addRow(row);
            }
            status.setText(Lang.t("عدد الصفوف: ") + model.getRowCount());
        } catch (Exception ex) {
            status.setText(Lang.t("تعذر تنفيذ التقرير — تأكد من الاتصال بقاعدة البيانات"));
        }
    }
    private JScrollPane scrollOf(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBorder(new javax.swing.border.LineBorder(Theme.LINE));
        return sp;
    }

}
