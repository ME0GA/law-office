package law_office;

public class OpponentsPanel extends CrudPanel {
    public OpponentsPanel() {
        super("إدارة الخصوم والشهود", "opponents", new F[]{
            new F("كود الخصم (PK)", "opponent_code", NUMBER),
            new F("اسم الخصم بالكامل", "opponent_name", TEXT),
            new F("رقم هوية الخصم", "national_id", TEXT),
            new F("اسم محامي الخصم", "lawyer_name", TEXT),
            new F("رقم هاتف محامي الخصم", "lawyer_phone", TEXT),
            new F("صفة الخصم في النزاع", "opponent_role", TEXT),
            new F("العنوان المختار للإعلانات", "announce_address", TEXT),
        });
    }
}
