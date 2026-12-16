package law_office;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class StatsPanel extends JPanel {

    private final ChartPanel byType = new ChartPanel("القضايا حسب النوع");
    private final ChartPanel byStatus = new ChartPanel("القضايا حسب الحالة");
    private final JLabel status = new JLabel(" ");

    public StatsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.IVORY);
        setBorder(Theme.screenFrame());
        add(Theme.titleBar("الإحصائيات والرسوم البيانية"), BorderLayout.NORTH);
        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
        charts.setBackground(Theme.IVORY);
        charts.setBorder(new javax.swing.border.EmptyBorder(14, 14, 14, 14));
        charts.setComponentOrientation(Lang.en ? ComponentOrientation.LEFT_TO_RIGHT : ComponentOrientation.RIGHT_TO_LEFT);
        charts.add(byType);
        charts.add(byStatus);
        add(charts, BorderLayout.CENTER);
        status.setFont(Theme.LABEL);
        status.setForeground(Theme.MUTED);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        add(status, BorderLayout.SOUTH);
        load();
    }

    public void load() {
        try (Connection con = DBConnection.getConnection()) {
            byType.setData(query(con,
                    "SELECT case_type, COUNT(*) FROM cases GROUP BY case_type"));
            byStatus.setData(query(con,
                    "SELECT case_status, COUNT(*) FROM cases GROUP BY case_status"));
            status.setText(" ");
        } catch (SQLException ex) {
            status.setText(Lang.t("تعذر الاتصال بقاعدة البيانات — تأكد من تشغيل Oracle وبيانات الاتصال"));
        }
        repaint();
    }

    private List<Object[]> query(Connection con, String sql) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        }
        return rows;
    }

    static class ChartPanel extends JPanel {

        private final String title;
        private List<Object[]> data = new ArrayList<>();

        ChartPanel(String title) {
            this.title = title;
            setBackground(Theme.CARD);
            setBorder(new javax.swing.border.LineBorder(Theme.LINE));
        }

        void setData(List<Object[]> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setFont(Theme.HEAD);
            g2.setColor(Theme.GOLD2);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(Lang.t(title), (w - fm.stringWidth(Lang.t(title))) / 2, 42);
            if (data.isEmpty()) {
                g2.setFont(Theme.LABEL);
                g2.setColor(Theme.MUTED);
                String msg = Lang.t("لا توجد بيانات بعد");
                g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, h / 2);
                g2.dispose();
                return;
            }
            int max = 1;
            for (Object[] row : data) {
                max = Math.max(max, (Integer) row[1]);
            }
            int top = 80;
            int bottom = h - 70;
            int chartH = bottom - top;
            int slot = (w - 80) / data.size();
            int barW = Math.min(74, slot - 26);
            g2.setColor(Theme.LINE);
            g2.drawLine(40, bottom, w - 40, bottom);
            Color[] palette = {
                new Color(212, 175, 55), new Color(96, 165, 250),
                new Color(52, 211, 153), new Color(248, 113, 113),
                new Color(192, 132, 252), new Color(251, 191, 36)};
            for (int i = 0; i < data.size(); i++) {
                String label = String.valueOf(data.get(i)[0]);
                int value = (Integer) data.get(i)[1];
                int barH = (int) ((double) value / max * chartH);
                int x = w - 40 - (i + 1) * slot + (slot - barW) / 2;
                int y = bottom - barH;
                Color c = palette[i % palette.length];
                g2.setPaint(new GradientPaint(x, y, c.brighter(),
                        x, bottom, c.darker()));
                g2.fill(new RoundRectangle2D.Float(x, y, barW, barH, 12, 12));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2.setColor(Theme.INK);
                String v = String.valueOf(value);
                g2.drawString(v, x + (barW - g2.getFontMetrics().stringWidth(v)) / 2, y - 10);
                g2.setFont(Theme.LABEL);
                g2.setColor(Theme.LABEL_FG);
                g2.drawString(Lang.t(label),
                        x + (barW - g2.getFontMetrics().stringWidth(Lang.t(label))) / 2, bottom + 28);
            }
            g2.dispose();
        }
    }
}
