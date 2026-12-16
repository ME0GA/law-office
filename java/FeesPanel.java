package law_office;

import javax.swing.*;
import javax.swing.event.*;

public class FeesPanel extends CrudPanel {
    public FeesPanel() {
        super("الأتعاب والمصروفات القضائية", "fees_expenses", new F[]{
            new F("كود الفاتورة / الأتعاب (PK)", "invoice_code", NUMBER),
            new F("كود القضية (FK)", "case_code", NUMBER),
            new F("كود الموكل (FK)", "client_code", NUMBER),
            new F("إجمالي الأتعاب المتفق عليها", "total_fees", NUMBER),
            new F("المصروفات القضائية الفعلية", "actual_expenses", NUMBER),
            new F("الدفعات السابقة (المدفوع)", "paid_amount", NUMBER),
            new F("المبلغ المتبقي", "remaining_amount", NUMBER).computed(),
            new F("طريقة الدفع", "payment_method", new String[]{
                "نقدي", "شيك", "تحويل بنكي"}),
            new F("تاريخ الدفع", "payment_date", DATE),
        });

        DocumentListener calc = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalc(); }
            public void removeUpdate(DocumentEvent e) { recalc(); }
            public void changedUpdate(DocumentEvent e) { recalc(); }
        };
        for (int i : new int[]{3, 4, 5})
            ((JTextField) inputs[i]).getDocument().addDocumentListener(calc);
    }

    private double num(int i) {
        try { return Double.parseDouble(text(i)); } catch (Exception e) { return 0; }
    }

    private void recalc() {
        setText(6, String.valueOf(num(3) + num(4) - num(5)));
    }
}
