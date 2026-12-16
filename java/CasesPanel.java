package law_office;

public class CasesPanel extends CrudPanel {
    public CasesPanel() {
        super("تكويد وإدارة القضايا والملفات القانونية", "cases", new F[]{
            new F("كود القضية (PK)", "case_code", NUMBER),
            new F("كود الموكل (FK)", "client_code", NUMBER),
            new F("كود الخصم (FK)", "opponent_code", NUMBER),
            new F("رقم القضية في المحكمة", "court_case_number", TEXT),
            new F("رقم الجدول", "roll_number", TEXT),
            new F("السنة", "case_year", NUMBER),
            new F("اسم المحكمة", "court_name", TEXT),
            new F("الدائرة القضائية", "circuit", TEXT),
            new F("نوع القضية", "case_type", new String[]{
                "مدني", "جنائي", "تجاري", "أحوال شخصية", "إداري"}),
            new F("موضوع القضية والطلبات", "subject", TEXT),
            new F("المحامي المسؤول", "responsible_lawyer", TEXT),
            new F("حالة القضية", "case_status", new String[]{
                "متداولة", "محجوزة للحكم", "منتهية", "كسبت", "خسرت"}),
        });
    }
}
