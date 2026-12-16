package law_office;

public class ClientsPanel extends CrudPanel {
    public ClientsPanel() {
        super("إدارة الموكلين والتوكيلات", "clients", new F[]{
            new F("كود الموكل (PK)", "client_code", NUMBER),
            new F("اسم الموكل بالكامل", "client_name", TEXT),
            new F("رقم الهوية / الرقم القومي", "national_id", TEXT),
            new F("رقم التوكيل", "poa_number", TEXT),
            new F("تاريخ التوكيل", "poa_date", DATE),
            new F("مقر مكتب التوثيق", "poa_office", TEXT),
            new F("رقم الهاتف", "phone", TEXT),
            new F("البريد الإلكتروني", "email", TEXT),
            new F("العنوان", "address", TEXT),
            new F("صفة الموكل", "client_role", new String[]{
                "مدعي", "مدعى عليه", "مجني عليه", "متهم"}),
            new F("ملاحظات وتنبيهات", "notes", TEXT),
        });
    }
}
