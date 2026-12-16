package law_office;

import java.awt.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public abstract class CrudPanel extends JPanel {

    public static final int TEXT = 0, NUMBER = 1, DATE = 2, COMBO = 3;

    protected static class F {
        String label, col;
        int type;
        String[] options;
        boolean computed;
        F(String label, String col, int type) { this.label = label; this.col = col; this.type = type; }
        F(String label, String col, String[] options) { this(label, col, COMBO); this.options = options; }
        F computed() { computed = true; return this; }
    }

    private final String table;
    private final F[] fields;
    protected final JComponent[] inputs;
    protected final JTable dataTable;
    private final DefaultTableModel model;
    private final JLabel status = new JLabel(" ");
    private final JTextField searchField = Theme.field();

    protected CrudPanel(String title, String table, F[] fields) {
        this.table = table;
        this.fields = fields;
        this.inputs = new JComponent[fields.length];
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(Theme.titleBar(title), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 4, 14, 12));
        form.setBackground(Theme.CARD);
        form.setBorder(new CompoundBorder(new Theme.RoundedBorder(Theme.LINE, 18),
                new EmptyBorder(16, 18, 16, 18)));
        form.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        for (int i = 0; i < fields.length; i++) {
            form.add(Theme.label(Lang.t(fields[i].label) + ":"));
            JComponent in = fields[i].type == COMBO
                    ? Theme.combo(fields[i].options) : Theme.field();
            if (i == 0 || fields[i].computed) {
                in.setEnabled(false);
                in.setBackground(Theme.ROW2);
            }
            inputs[i] = in;
            form.add(in);
        }
        while (form.getComponentCount() % 4 != 0) form.add(new JLabel());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        bar.setBackground(Theme.IVORY);
        bar.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        JButton add = Theme.button(Lang.t("إضافة"), true);
        JButton upd = Theme.button(Lang.t("تعديل"), false);
        JButton del = Theme.button(Lang.t("حذف"), false);
        JButton clr = Theme.button(Lang.t("تفريغ الحقول"), false);
        add.addActionListener(e -> insert());
        upd.addActionListener(e -> update());
        del.addActionListener(e -> delete());
        clr.addActionListener(e -> clear());
        searchField.setPreferredSize(new Dimension(200, 36));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        bar.add(add); bar.add(upd); bar.add(del); bar.add(clr);
        bar.add(Theme.label(Lang.t("بحث:"))); bar.add(searchField);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setBackground(Theme.IVORY);
        top.setBorder(new EmptyBorder(8, 12, 0, 12));
        top.add(form, BorderLayout.CENTER);
        top.add(bar, BorderLayout.SOUTH);
        north.add(top, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        String[] cols = new String[fields.length];
        for (int i = 0; i < fields.length; i++) cols[i] = Lang.t(fields[i].label);
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        dataTable = new JTable(model);
        Theme.styleTable(dataTable);
        dataTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { fillFromRow(); }
        });
        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setBackground(Theme.IVORY);
        bottom.setBorder(new EmptyBorder(0, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(dataTable);
        scroll.getViewport().setBackground(Theme.CARD);
        bottom.add(scroll, BorderLayout.CENTER);
        status.setFont(Theme.FIELD);
        status.setForeground(Theme.MUTED);
        bottom.add(status, BorderLayout.SOUTH);
        add(bottom, BorderLayout.CENTER);
        dataTable.setPreferredScrollableViewportSize(new Dimension(0, 190));

        loadData();
    }

    protected String text(int i) {
        JComponent c = inputs[i];
        if (c instanceof JComboBox) return String.valueOf(((JComboBox<?>) c).getSelectedItem());
        return ((JTextField) c).getText().trim();
    }

    protected void setText(int i, String v) {
        JComponent c = inputs[i];
        if (c instanceof JComboBox) ((JComboBox<?>) c).setSelectedItem(v);
        else ((JTextField) c).setText(v);
    }

    private void bind(PreparedStatement ps, int idx, F f, String v) throws SQLException {
        if (v.isEmpty()) { ps.setObject(idx, null); return; }
        switch (f.type) {
            case NUMBER: ps.setDouble(idx, Double.parseDouble(v)); break;
            case DATE:   ps.setDate(idx, java.sql.Date.valueOf(v.substring(0, 10))); break;
            default:     ps.setString(idx, v);
        }
    }

    private java.util.List<Integer> writable() {
        java.util.List<Integer> w = new ArrayList<>();
        for (int i = 1; i < fields.length; i++) if (!fields[i].computed) w.add(i);
        return w;
    }

    public void loadData() {
        model.setRowCount(0);
        StringBuilder sql = new StringBuilder("SELECT ");
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sql.append(", ");
            sql.append(fields[i].col);
        }
        sql.append(" FROM ").append(table).append(" ORDER BY ").append(fields[0].col);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            while (rs.next()) {
                Object[] row = new Object[fields.length];
                for (int i = 0; i < fields.length; i++) {
                    Object o = rs.getObject(i + 1);
                    String s = o == null ? "" : o.toString();
                    if (fields[i].type == DATE && s.length() > 10) s = s.substring(0, 10);
                    row[i] = s;
                }
                model.addRow(row);
            }
            status.setText(Lang.t("عدد السجلات: ") + model.getRowCount());
        } catch (SQLException ex) {
            status.setText(Lang.t("تعذر الاتصال بقاعدة البيانات — تأكد من تشغيل Oracle وبيانات الاتصال"));
        }
    }

    private void insert() {
        java.util.List<Integer> w = writable();
        StringBuilder cols = new StringBuilder(), qs = new StringBuilder();
        for (int k = 0; k < w.size(); k++) {
            if (k > 0) { cols.append(", "); qs.append(", "); }
            cols.append(fields[w.get(k)].col); qs.append("?");
        }
        String sql = "INSERT INTO " + table + " (" + cols + ") VALUES (" + qs + ")";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int k = 0; k < w.size(); k++) bind(ps, k + 1, fields[w.get(k)], text(w.get(k)));
            ps.executeUpdate();
            DBConnection.logActivity(Lang.t("إضافة"), table);
            JOptionPane.showMessageDialog(this, Lang.t("تمت الإضافة بنجاح"));
            loadData(); clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, Lang.t("خطأ في الإضافة: ") + ex.getMessage());
        }
    }

    private void update() {
        if (text(0).isEmpty()) {
            JOptionPane.showMessageDialog(this, Lang.t("اختار صف من الجدول الأول عشان تعدّله"));
            return;
        }
        java.util.List<Integer> w = writable();
        StringBuilder set = new StringBuilder();
        for (int k = 0; k < w.size(); k++) {
            if (k > 0) set.append(", ");
            set.append(fields[w.get(k)].col).append("=?");
        }
        String sql = "UPDATE " + table + " SET " + set + " WHERE " + fields[0].col + "=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int k = 0; k < w.size(); k++) bind(ps, k + 1, fields[w.get(k)], text(w.get(k)));
            bind(ps, w.size() + 1, fields[0], text(0));
            ps.executeUpdate();
            DBConnection.logActivity(Lang.t("تعديل"), table);
            JOptionPane.showMessageDialog(this, Lang.t("تم التعديل بنجاح"));
            loadData(); clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, Lang.t("خطأ في التعديل: ") + ex.getMessage());
        }
    }

    private void delete() {
        if (text(0).isEmpty()) {
            JOptionPane.showMessageDialog(this, Lang.t("اختار صف من الجدول الأول عشان تحذفه"));
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                Lang.t("متأكد إنك عايز تحذف السجل رقم ") + text(0) + "؟",
                Lang.t("تأكيد الحذف"), JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM " + table + " WHERE " + fields[0].col + "=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, 1, fields[0], text(0));
            ps.executeUpdate();
            DBConnection.logActivity(Lang.t("حذف"), table);
            JOptionPane.showMessageDialog(this, Lang.t("تم الحذف بنجاح"));
            loadData(); clear();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, Lang.t("خطأ في الحذف: ") + ex.getMessage());
        }
    }

    protected void clear() {
        for (int i = 0; i < fields.length; i++) {
            if (inputs[i] instanceof JComboBox) ((JComboBox<?>) inputs[i]).setSelectedIndex(0);
            else ((JTextField) inputs[i]).setText("");
        }
        dataTable.clearSelection();
    }

    private void fillFromRow() {
        int r = dataTable.getSelectedRow();
        if (r < 0) return;
        int m = dataTable.convertRowIndexToModel(r);
        for (int i = 0; i < fields.length; i++)
            setText(i, String.valueOf(model.getValueAt(m, i)));
    }

    private void filter() {
        String q = searchField.getText().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        dataTable.setRowSorter(sorter);
        if (!q.isEmpty()) sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
    }
}
