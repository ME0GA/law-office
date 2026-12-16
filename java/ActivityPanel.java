package law_office;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ActivityPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{Lang.t("الكود"),Lang.t("المستخدم"),Lang.t("العملية"),Lang.t("التفاصيل"),Lang.t("الوقت")}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JLabel status = new JLabel(" ");

    public ActivityPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        add(Theme.titleBar("سجل النشاط"), BorderLayout.NORTH);
        JTable table = new JTable(model);
        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new javax.swing.border.EmptyBorder(12, 12, 12, 12));
        scroll.getViewport().setBackground(Theme.CARD);
        add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottom.setBackground(Theme.IVORY);
        bottom.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        JButton refresh = Theme.button("تحديث", true);
        refresh.setPreferredSize(new Dimension(170, 46));
        refresh.addActionListener(e -> load());
        JButton clear = Theme.button("مسح السجل", false);
        clear.setPreferredSize(new Dimension(170, 46));
        clear.addActionListener(e -> clearLog());
        JButton backup = Theme.button("نسخة احتياطية", false);
        backup.setPreferredSize(new Dimension(190, 46));
        backup.addActionListener(e -> BackupUtil.backup(this));
        JButton restore = Theme.button("استعادة نسخة", false);
        restore.setPreferredSize(new Dimension(190, 46));
        restore.addActionListener(e -> {
            BackupUtil.restore(this);
            load();
        });
        bottom.add(refresh);
        bottom.add(clear);
        bottom.add(backup);
        bottom.add(restore);
        status.setFont(Theme.LABEL);
        status.setForeground(Theme.MUTED);
        bottom.add(status);
        add(bottom, BorderLayout.SOUTH);
        load();
    }

    public void load() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT log_code, username, action, details, "
                     + "TO_CHAR(log_time, 'YYYY-MM-DD HH24:MI') "
                     + "FROM activity_log ORDER BY log_code DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5)});
            }
            status.setText(Lang.t("عدد العمليات المسجلة: ") + model.getRowCount());
        } catch (SQLException ex) {
            status.setText(Lang.t("جدول سجل النشاط غير موجود — شغّل كود إنشائه في SQL Developer"));
        }
    }

    private void clearLog() {
        int ok = JOptionPane.showConfirmDialog(this,
                Lang.t("متأكد إنك عاوز تمسح سجل النشاط كله؟"), Lang.t("تأكيد المسح"),
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM activity_log");
            load();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Lang.t("خطأ في المسح: ") + ex.getMessage());
        }
    }
}
