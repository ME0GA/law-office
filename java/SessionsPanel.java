package law_office;

public class SessionsPanel extends CrudPanel {
    public SessionsPanel() {
        super("جدول الجلسات والإجراءات القانونية", "sessions", new F[]{
            new F("كود الجلسة (PK)", "session_code", NUMBER),
            new F("كود القضية (FK)", "case_code", NUMBER),
            new F("تاريخ الجلسة القادمة", "session_date", DATE),
            new F("وقت الجلسة", "session_time", TEXT),
            new F("قرار الجلسة السابقة", "previous_decision", TEXT),
            new F("المطلوب إعداده", "required_prep", new String[]{
                "مذكرة دفاع", "مستندات", "حضور شهود", "إعلان"}),
            new F("المحامي المكلف بالحضور", "assigned_lawyer", TEXT),
            new F("حالة الجلسة", "session_status", new String[]{
                "قادمة", "تم الحضور", "تم التأجيل"}),
        });
    }
}
