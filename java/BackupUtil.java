package law_office;

import java.awt.Component;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.*;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class BackupUtil {

    private static final String[][] TABLES = {
        {"users", "user_code, username, password, full_name, user_type, permissions, status"},
        {"clients", "client_code, client_name, national_id, poa_number, poa_date, poa_office, phone, email, address, client_role, notes"},
        {"opponents", "opponent_code, opponent_name, national_id, lawyer_name, lawyer_phone, opponent_role, announce_address"},
        {"cases", "case_code, client_code, opponent_code, court_case_number, roll_number, case_year, court_name, circuit, case_type, subject, responsible_lawyer, case_status"},
        {"sessions", "session_code, case_code, session_date, session_time, previous_decision, required_prep, assigned_lawyer, session_status"},
        {"documents", "document_code, case_code, document_name, document_type, file_path, added_date, description"},
        {"fees_expenses", "invoice_code, case_code, client_code, total_fees, actual_expenses, paid_amount, payment_method, payment_date"},
        {"activity_log", "log_code, username, action, details, log_time"}
    };

    private static final String[] DELETE_ORDER = {
        "fees_expenses", "documents", "sessions", "activity_log",
        "cases", "opponents", "clients", "users"
    };

    public static void backup(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Lang.t("حفظ النسخة الاحتياطية"));
        chooser.setSelectedFile(new File("law_office_backup.sql"));
        chooser.setFileFilter(new FileNameExtensionFilter("SQL Files", "sql"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".sql")) {
            file = new File(file.getAbsolutePath() + ".sql");
        }
        StringBuilder sb = new StringBuilder();
        try (Connection con = DBConnection.getConnection()) {
            for (String table : DELETE_ORDER) {
                sb.append("DELETE FROM ").append(table).append(";\n");
            }
            int total = 0;
            for (String[] t : TABLES) {
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery(
                             "SELECT " + t[1] + " FROM " + t[0])) {
                    int cols = rs.getMetaData().getColumnCount();
                    while (rs.next()) {
                        sb.append("INSERT INTO ").append(t[0])
                          .append(" (").append(t[1]).append(") VALUES (");
                        for (int i = 1; i <= cols; i++) {
                            if (i > 1) {
                                sb.append(", ");
                            }
                            sb.append(format(rs.getObject(i)));
                        }
                        sb.append(");\n");
                        total++;
                    }
                } catch (SQLException ignored) {
                }
            }
            Files.write(file.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            DBConnection.logActivity("نسخة احتياطية", file.getName());
            JOptionPane.showMessageDialog(parent,
                    Lang.t("تم حفظ النسخة الاحتياطية بنجاح\\nعدد السجلات: ") + total);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    Lang.t("خطأ في النسخ الاحتياطي: ") + ex.getMessage());
        }
    }

    public static void restore(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Lang.t("اختيار ملف النسخة الاحتياطية"));
        chooser.setFileFilter(new FileNameExtensionFilter("SQL Files", "sql"));
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(parent,
                Lang.t("الاستعادة هتمسح البيانات الحالية وتستبدلها ببيانات النسخة الاحتياطية.\\nمتأكد؟"),
                Lang.t("تأكيد الاستعادة"), JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String sql = new String(Files.readAllBytes(
                    chooser.getSelectedFile().toPath()), StandardCharsets.UTF_8);
            int done = 0;
            try (Connection con = DBConnection.getConnection();
                 Statement st = con.createStatement()) {
                for (String stmt : sql.split(";\\s*\\n")) {
                    String s = stmt.trim();
                    if (s.isEmpty()) {
                        continue;
                    }
                    st.execute(s);
                    done++;
                }
                con.commit();
            }
            DBConnection.logActivity(Lang.t("استعادة نسخة احتياطية"),
                    chooser.getSelectedFile().getName());
            JOptionPane.showMessageDialog(parent,
                    Lang.t("تمت الاستعادة بنجاح\\nعدد الأوامر المنفذة: ") + done);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    Lang.t("خطأ في الاستعادة: ") + ex.getMessage());
        }
    }

    private static String format(Object v) {
        if (v == null) {
            return "NULL";
        }
        if (v instanceof Number) {
            return v.toString();
        }
        if (v instanceof Timestamp) {
            return "TO_TIMESTAMP('" + v + "', 'YYYY-MM-DD HH24:MI:SS.FF')";
        }
        if (v instanceof java.sql.Date) {
            return "TO_DATE('" + v + "', 'YYYY-MM-DD')";
        }
        return "'" + v.toString().replace("'", "''") + "'";
    }
}
